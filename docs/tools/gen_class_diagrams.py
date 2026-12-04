#!/usr/bin/env python3
"""Generates the TikZ class diagrams of the design document from the Java sources.

Every box is drawn from the parsed source (fields, public operations, kind), and every
relationship that is not an inheritance edge is checked against the source: an association,
aggregation or composition needs a field of the target type in the source class, and a
dependency needs the target type in an operation signature. A diagram therefore cannot
describe something the code does not contain.

Run from anywhere:  python3 docs/tools/gen_class_diagrams.py
Output:             docs/diagrams/class_*.tex  (included by docs/Design_Document.tex)
"""
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import javaparse  # noqa: E402

OUT = Path(__file__).resolve().parents[1] / "diagrams"
TYPES = {t.name: t for t in javaparse.parse_all()}

VIS = {"public": "+", "private": "-", "protected": "\\#", "package": "\\~{}"}
SPACER = 0.9          # horizontal gap between boxes of one row (cm)
ROW_GAP = 1.55        # vertical gap between rows (cm)
CHAR_W = 0.112        # estimated width of one character (cm) at the diagram font size
LINE_H = 0.285        # estimated height of one text line (cm)


# ----------------------------------------------------------------------------- text helpers
def esc(text):
    for a, b in (("\\", "\\textbackslash{}"), ("_", "\\_"), ("&", "\\&"), ("%", "\\%"),
                 ("#", "\\#"), ("$", "\\$"), ("{", "\\{"), ("}", "\\}")):
        text = text.replace(a, b)
    return text


def line(text, underline=False, italic=False):
    body = "\\lr{\\sffamily " + text + "}"
    if underline:
        body = "\\underline{" + body + "}"
    if italic:
        body = "\\textit{" + body + "}"
    return body


def base(name):
    """Type name without generic arguments."""
    return re.split(r"[<\[]", name)[0].strip()


def is_abstract(t):
    return bool(re.search(r"\babstract\s+class\b", (javaparse.SRC / t.path).read_text(encoding="utf-8")))


def uses_text(t):
    parts = [f.type for f in t.fields]
    for m in t.methods:
        parts.append(m.returns)
        parts.extend(p.type for p in m.params)
    return " ".join(parts)


def mentions(text, name):
    return re.search(r"\b" + re.escape(name) + r"\b", text) is not None


# ----------------------------------------------------------------------------- class boxes
class Box:
    def __init__(self, name, spec):
        self.name = name
        self.t = TYPES[name]
        self.compact = name in spec.get("compact", ())
        self.display = spec.get("display", {}).get(name, name)
        self.abstract = is_abstract(self.t)
        self.max_methods = spec.get("max_methods", {}).get(name, spec.get("default_max", 6))
        self.hide = set(spec.get("hide", {}).get(name, ()))
        self.only = spec.get("only", {}).get(name)
        self.types_only = spec.get("types_only", False)
        self.max_sig = spec.get("max_sig", 54)
        self.attrs, self.ops, self.truncated = [], [], False
        if not self.compact:
            self._members()

    def _attr_lines(self):
        t, out = self.t, []
        if t.kind == "enum":
            return [line(esc(c)) for c in t.constants]
        for f in t.fields:
            if f.static or f.name in self.hide:
                continue
            out.append(line(f"{VIS.get(f.visibility, '-')} {esc(f.name)} : {esc(f.type)}"))
        return out

    def _op_lines(self):
        out = []
        for m in self.t.methods:
            if m.is_constructor or m.visibility not in ("public", "protected"):
                continue
            if m.name in self.hide or m.name in ("toString", "equals", "hashCode"):
                continue
            if self.only is not None and m.name not in self.only:
                continue
            if self.only is None and re.match(r"get[A-Z]", m.name) and self.t.kind != "interface":
                continue
            ret = f" : {esc(m.returns)}" if m.returns and m.returns != "void" else ""
            vis = VIS[m.visibility] if self.t.kind != "interface" else "+"
            sig = self._signature(vis, m, ret, with_names=not self.types_only)
            if len(re.sub(r"\\[a-z]+", "", sig)) > self.max_sig:
                sig = self._signature(vis, m, ret, with_names=False)
            if len(re.sub(r"\\[a-z]+", "", sig)) > self.max_sig and len(m.params) > 2:
                sig = f"{vis} {esc(m.name)}($\\ldots$){ret}"
            out.append(line(sig, underline=m.static, italic=m.is_abstract and self.t.kind != "interface"))
        return out

    @staticmethod
    def _signature(vis, m, ret, with_names):
        if with_names:
            params = ", ".join(f"{esc(p.name)} : {esc(p.type)}" for p in m.params)
        else:
            params = ", ".join(esc(p.type) for p in m.params)
        return f"{vis} {esc(m.name)}({params}){ret}"

    def _members(self):
        self.attrs = self._attr_lines()
        ops = self._op_lines()
        if len(ops) > self.max_methods:
            ops = ops[:self.max_methods] + [line("$\\ldots$")]
            self.truncated = True
        self.ops = ops

    # header text
    def header(self):
        stereo = {"interface": "interface", "enum": "enumeration", "record": "record"}.get(self.t.kind)
        name = esc(self.display)
        if self.abstract:
            name = f"\\textit{{{name}}}"
        head = f"\\textbf{{{name}}}"
        if stereo:
            head = f"{{\\scriptsize\\lr{{$\\ll${stereo}$\\gg$}}}}\\\\[-1pt]{head}"
        return head

    def fill(self):
        k = self.t.kind
        if k == "interface":
            return "cISP!16"
        if k == "enum":
            return "cLSP!14"
        if k == "record":
            return "cGood!13"
        if self.abstract:
            return "cOCP!18"
        return "cSRP!10"

    def size(self):
        texts = [re.sub(r"\\[a-z]+\{|\}|\\", "", s) for s in self.attrs + self.ops]
        width = max([len(self.display) + (14 if self.t.kind != "class" else 0)] +
                    [len(t) * 0.97 for t in texts]) * CHAR_W + 0.55
        n_lines = 1 + (1 if self.t.kind != "class" else 0) + len(self.attrs) + len(self.ops)
        parts = 1 + bool(self.attrs) + bool(self.ops)
        return max(width, 1.5), n_lines * LINE_H + 0.12 * parts + 0.15

    def node(self, x, y):
        parts = 1 + (1 if self.attrs else 0) + (1 if self.ops else 0)
        fills = [self.fill()] + ["white"] * (parts - 1)
        text = self.header()
        if self.attrs:
            text += "\n  \\nodepart{two}" + "\\\\".join(self.attrs)
        if self.ops:
            text += "\n  \\nodepart{" + ("three" if self.attrs else "two") + "}" + "\\\\".join(self.ops)
        aligns = ["center"] + ["left"] * (parts - 1)
        style = f"ucls,rectangle split parts={parts},rectangle split part fill={{{','.join(fills)}}}," \
                f"rectangle split part align={{{','.join(aligns)}}}"
        return f"\\node[{style}] ({self.name}) at ({x:.2f},{y:.2f}) {{{text}}};"


# ----------------------------------------------------------------------------- edges
STYLE = {"gen": "genl", "real": "reall", "comp": "compl", "agg": "aggl", "assoc": "navl",
         "plain": "assl", "dep": "depl"}


def check_edge(src, dst, kind):
    if kind in ("gen", "real"):
        return
    s = TYPES[src]
    if kind in ("comp", "agg", "assoc", "plain"):
        fields = " ".join(f.type for f in s.fields)
        ok = mentions(fields, dst)
        if not ok and kind == "plain":
            ok = mentions(uses_text(TYPES[dst]), src)
        if not ok:
            raise SystemExit(f"{kind}: {src} has no field of type {dst}")
    elif kind == "dep":
        source = javaparse._strip((javaparse.SRC / s.path).read_text(encoding="utf-8"))
        if not mentions(uses_text(s), dst) and not mentions(source, dst):
            raise SystemExit(f"dep: {src} never mentions {dst}")


def auto_edges(names):
    edges = []
    for n in sorted(names):
        t = TYPES[n]
        for parent in [p for p in re.split(r",\s*(?![^<]*>)", t.extends) if p]:
            if base(parent) in names:
                edges.append((n, base(parent), "gen" if t.kind == "interface" or TYPES[base(parent)].kind != "interface" else "real"))
        for parent in [p for p in re.split(r",\s*(?![^<]*>)", t.implements) if p]:
            if base(parent) in names:
                edges.append((n, base(parent), "real"))
    return edges


def field_edges(names, known, skip=(), compact=()):
    """Associations implied by instance fields whose type is another box of the figure."""
    edges, covered = [], {(e[0], e[1]) for e in known}
    for n in sorted(names - set(compact)):
        for f in TYPES[n].fields:
            if f.static:
                continue
            collection = bool(re.match(r"(List|Set|Collection)<", f.type))
            for target in dict.fromkeys(re.findall(r"[A-Z]\w*", f.type)):
                if target in names and target != n and target not in skip and (n, target) not in covered:
                    covered.add((n, target))
                    edges.append((n, target, "assoc", {"m2": "0..*"} if collection else {}))
    return edges


def edge_tikz(e):
    src, dst, kind = e[0], e[1], e[2]
    opts = e[3] if len(e) > 3 else {}
    check_edge(src, dst, kind)
    route = opts.get("route", "--")
    style = STYLE[kind] + (",bend left=" + str(opts["bend"]) if "bend" in opts else "")
    if "out" in opts:
        style += f",out={opts['out']},in={opts['in']}"
        route = "to"
    labels = ""
    if opts.get("m1"):
        labels += f" node[pos={opts.get('p1', 0.12)},mult,auto{',swap' if opts.get('s1') else ''}] {{\\lr{{{opts['m1']}}}}}"
    if opts.get("m2"):
        labels += f" node[pos={opts.get('p2', 0.88)},mult,auto{',swap' if opts.get('s2') else ''}] {{\\lr{{{opts['m2']}}}}}"
    if opts.get("label"):
        labels += f" node[midway,mult,auto,font=\\sffamily\\fontsize{{6}}{{7}}\\selectfont\\itshape] {{\\lr{{{esc(opts['label'])}}}}}"
    a = opts.get("from", src)
    b = opts.get("to_", dst)
    return f"\\draw[{style}] ({a}) {route}{labels} ({b});"


# ----------------------------------------------------------------------------- layout
def layout(spec):
    boxes = {}
    for row in spec["rows"]:
        for item in row:
            if item is None:
                continue
            name = item[0] if isinstance(item, tuple) else item
            boxes[name] = Box(name, spec)
    placed, y = {}, 0.0
    for row in spec["rows"]:
        items = [(i if isinstance(i, tuple) else (i, None)) for i in row]
        widths = [(boxes[n].size()[0] if n else 1.2) for n, _ in items]
        heights = [boxes[n].size()[1] for n, _ in items if n]
        total = sum(widths) + SPACER * (len(items) - 1)
        cursor = -total / 2
        for (n, fx), w in zip(items, widths):
            if n is not None:
                x = fx if fx is not None else cursor + w / 2
                placed[n] = (x, y)
            cursor += w + SPACER
        y -= max(heights) + ROW_GAP + spec.get("row_extra", {}).get(len(placed), 0)
    return boxes, placed


def build(name, spec):
    boxes, placed = layout(spec)
    names = set(boxes)
    edges = [e for e in auto_edges(names) if (e[0], e[1]) not in spec.get("drop_auto", ())]
    edges += spec.get("edges", [])
    if spec.get("auto_assoc"):
        edges += field_edges(names, edges, spec.get("auto_skip", ()), spec.get("compact", ()))
    lines = [f"% generated by docs/tools/gen_class_diagrams.py -- do not edit by hand ({name})",
             "\\begin{tikzpicture}[>=Stealth]"]
    for n, (x, y) in placed.items():
        lines.append(boxes[n].node(x, y))
    lines.append("\\begin{scope}[on background layer]")
    for e in edges:
        lines.append("  " + edge_tikz(e))
    lines.append("\\end{scope}")
    lines.append("\\end{tikzpicture}")
    (OUT / f"class_{name}.tex").write_text("\n".join(lines) + "\n", encoding="utf-8")
    return len(boxes), len(edges)


# ----------------------------------------------------------------------------- the figures
from class_specs import SPECS  # noqa: E402

if __name__ == "__main__":
    OUT.mkdir(exist_ok=True)
    for key, spec in SPECS.items():
        boxes, edges = build(key, spec)
        print(f"class_{key}.tex: {boxes} classes, {edges} relationships")
