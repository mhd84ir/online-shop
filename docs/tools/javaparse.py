"""A small regex/brace-depth reader for the Java sources of this project.

It extracts, for every top-level type, its kind, fields, enum constants, constructors and methods
(with parameter lists and return types). The code base is regular enough (one top-level type per
file, 4-space indentation, no generics-heavy declarations) for this to be reliable.
"""
import re
from dataclasses import dataclass, field
from pathlib import Path

SRC = Path(__file__).resolve().parents[2] / "src" / "main" / "java"


@dataclass
class Param:
    type: str
    name: str


@dataclass
class Method:
    name: str
    visibility: str          # public / private / protected / package
    static: bool
    returns: str             # '' for constructors
    params: list
    is_constructor: bool = False
    is_override: bool = False
    is_abstract: bool = False


@dataclass
class Field:
    name: str
    type: str
    visibility: str
    static: bool
    final: bool


@dataclass
class JType:
    name: str
    kind: str                # class / record / enum / interface
    layer: str               # model / exception / service / cli / main
    path: str
    implements: str = ""
    extends: str = ""
    fields: list = field(default_factory=list)
    constants: list = field(default_factory=list)
    methods: list = field(default_factory=list)
    components: list = field(default_factory=list)


def _strip(text):
    """Remove comments and string/char literal contents, keeping line structure."""
    out, i, n = [], 0, len(text)
    while i < n:
        c = text[i]
        if text.startswith("//", i):
            while i < n and text[i] != "\n":
                i += 1
        elif text.startswith("/*", i):
            j = text.index("*/", i) + 2
            out.append("\n" * text.count("\n", i, j))
            i = j
        elif c == '"':
            i += 1
            while text[i] != '"':
                i += 2 if text[i] == "\\" else 1
            i += 1
            out.append('""')
        elif c == "'":
            i += 1
            while text[i] != "'":
                i += 2 if text[i] == "\\" else 1
            i += 1
            out.append("' '")
        else:
            out.append(c)
            i += 1
    return "".join(out)


def _split_params(raw):
    raw = raw.strip()
    if not raw:
        return []
    parts, depth, cur = [], 0, ""
    for ch in raw:
        if ch == "<":
            depth += 1
        elif ch == ">":
            depth -= 1
        if ch == "," and depth == 0:
            parts.append(cur)
            cur = ""
        else:
            cur += ch
    parts.append(cur)
    params = []
    for p in parts:
        p = re.sub(r"\bfinal\b", "", p).strip()
        t, n = p.rsplit(" ", 1)
        params.append(Param(t.strip(), n.strip()))
    return params


def _layer(path):
    """The package of a source file, relative to org.example (empty for the root package)."""
    rel = path.relative_to(SRC / "org" / "example")
    return ".".join(rel.parts[:-1]) or "root"


def parse_file(path):
    raw = path.read_text(encoding="utf-8")
    text = _strip(raw)
    header = re.search(
        r"^(?:public\s+)?(?:final\s+)?(?:abstract\s+)?(class|record|enum|interface)\s+(\w+)", text, re.M)
    kind, name = header.group(1), header.group(2)
    jt = JType(name, kind, _layer(path), str(path.relative_to(SRC)))
    # header tail: record components, extends, implements
    head_end = text.index("{", header.start())
    head = text[header.start():head_end]
    if kind == "record":
        comps = head[head.index("(") + 1:head.rindex(")")]
        for p in _split_params(comps):
            jt.components.append(p)
            jt.fields.append(Field(p.name, p.type, "private", False, True))
    m = re.search(r"implements\s+([\w, <>]+)", head)
    if m:
        jt.implements = m.group(1).strip()
    # a class extends one type, an interface may extend several; generic arguments are kept
    m = re.search(r"extends\s+(.+?)(?=\s+implements\b|\s*$)", head, re.S)
    if m:
        jt.extends = re.sub(r"\s+", " ", m.group(1)).strip()

    # walk the class body at depth 1
    body = text[head_end + 1:]
    if kind == "enum":
        paren, cut = 0, None
        for idx, ch in enumerate(body):
            paren += {"(": 1, ")": -1}.get(ch, 0)
            if paren == 0 and ch in ";}":
                cut = idx
                break
        const_text = body[:cut]
        parts, cur, paren = [], "", 0
        for ch in const_text:
            paren += {"(": 1, ")": -1}.get(ch, 0)
            if ch == "," and paren == 0:
                parts.append(cur)
                cur = ""
            else:
                cur += ch
        parts.append(cur)
        for part in parts:
            m = re.match(r"\s*([A-Z][A-Z_0-9]*)", part)
            if m:
                jt.constants.append(m.group(1))
        body = body[cut + 1:] if body[cut] == ";" else "}"
    depth, i, n = 1, 0, len(body)
    decl, pending_ann = "", []
    in_enum_consts = False
    while i < n and depth > 0:
        c = body[i]
        if depth == 1:
            if c == "{" or c == ";" or c == "}":
                stmt = " ".join(decl.split())
                if c == "}" and depth == 1:
                    depth = 0
                    break
                if stmt:
                    _handle(jt, stmt, c, pending_ann, in_enum_consts)
                    if in_enum_consts and c == ";":
                        in_enum_consts = False
                    pending_ann = []
                decl = ""
                if c == "{":
                    depth += 1
                    # skip nested block
                    d = 1
                    i += 1
                    while d:
                        d += {"{": 1, "}": -1}.get(body[i], 0)
                        i += 1
                    depth -= 1
                    continue
            else:
                decl += c
        i += 1
    return jt


_MODS = ("public", "private", "protected", "static", "final", "abstract", "default", "synchronized")


def _handle(jt, stmt, terminator, _ann, in_enum_consts):
    ann = re.findall(r"@\w+", stmt)
    stmt = re.sub(r"@\w+(\([^)]*\))?\s*", "", stmt).strip()
    words = stmt.split("(")[0].split("=")[0].split()
    mods = [w for w in words if w in _MODS]
    visibility = next((w for w in mods if w in ("public", "private", "protected")), "package")
    static = "static" in mods
    final = "final" in mods
    abstract = "abstract" in mods
    if "(" in stmt.split("=")[0]:
        head, rest = stmt.split("(", 1)
        params_raw = rest[: rest.rindex(")")] if ")" in rest else rest
        hw = [w for w in head.split() if w not in _MODS]
        if len(hw) == 1:
            m = Method(hw[0], visibility, static, "", _split_params(params_raw), True)
        else:
            m = Method(hw[-1], visibility, static, " ".join(hw[:-1]), _split_params(params_raw))
        m.is_override = "@Override" in ann
        m.is_abstract = abstract or (jt.kind == "interface" and terminator == ";")
        if jt.kind == "interface" and visibility == "package":
            m.visibility = "public"
        jt.methods.append(m)
    elif jt.kind == "record" and re.match(r"^(public\s+)?%s\s*$" % jt.name, stmt) and terminator == "{":
        # compact canonical constructor
        jt.methods.append(Method(jt.name, "public", False, "", list(jt.components), True))
    else:
        hw = [w for w in stmt.split("=")[0].split() if w not in _MODS]
        if len(hw) >= 2:
            jt.fields.append(Field(hw[-1], " ".join(hw[:-1]), visibility, static, final))


def parse_all():
    types = []
    for path in sorted(SRC.rglob("*.java")):
        types.append(parse_file(path))
    return types


if __name__ == "__main__":
    for t in parse_all():
        print(f"== {t.layer}/{t.kind} {t.name} {t.implements} consts={t.constants}")
        for f in t.fields:
            print("   F", f.visibility, "static" if f.static else "", f.type, f.name)
        for m in t.methods:
            print("   M", m.visibility, "static" if m.static else "", m.returns or "<init>", m.name,
                  "(" + ", ".join(f"{p.type} {p.name}" for p in m.params) + ")")
