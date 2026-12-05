"""Layout and relationship specs of the class diagrams (see gen_class_diagrams.py).

rows        boxes of each row, left to right; a (name, x) tuple pins the x position, None leaves a gap
edges       (source, target, kind, options); kinds gen real comp agg assoc plain dep
            options m1/m2 = multiplicity next to source/target, route, label, p1/p2 label positions
compact     boxes drawn with the name only (they are detailed in another figure)
"""

SPECS = {}

SPECS["model_accounts"] = dict(
    rows=[
        ["UserSession", "UserRole", "PasswordRecoveryToken"],
        ["Email", "User", "PhoneNumber"],
        ["Address", "ShippingAddress"],
        [None, "PostalCode"],
    ],
    max_methods={"User": 7, "Address": 5},
    edges=[
        ("UserSession", "UserRole", "assoc", dict(m2="1")),
        ("User", "UserRole", "assoc", dict(m2="1", m1="*")),
        ("User", "Email", "assoc", dict(m2="0..1", m1="1")),
        ("User", "PhoneNumber", "assoc", dict(m2="0..1", m1="1")),
        ("User", "Address", "comp", dict(m2="0..*", m1="1")),
        ("Address", "PhoneNumber", "assoc", dict(m2="1")),
        ("Address", "PostalCode", "assoc", dict(m2="1")),
        ("Address", "ShippingAddress", "dep", dict(label="creates")),
        ("ShippingAddress", "PhoneNumber", "assoc", dict(m2="1")),
        ("ShippingAddress", "PostalCode", "assoc", dict(m2="1")),
    ],
)

SPECS["repository"] = dict(
    rows=[
        ["Repository"],
        ["UserRepository", "CategoryRepository", "InMemoryRepository", "ProductRepository", "OrderRepository"],
        ["InMemoryUserRepository", "InMemoryCategoryRepository", "InMemoryProductRepository", "InMemoryOrderRepository"],
        ["CartRepository", "PaymentRepository"],
        ["InMemoryCartRepository", "InMemoryPaymentRepository"],
        ["RecoveryTokenRepository", "SessionRepository"],
        ["InMemoryRecoveryTokenRepository", "InMemorySessionRepository"],
    ],
    display={"Repository": "Repository<T>", "InMemoryRepository": "InMemoryRepository<T>"},
    default_max=4,
)

SPECS["model_catalog"] = dict(
    rows=[
        ["Rating", "Review", "User"],
        ["Category", "Product", "Money"],
        ["StockLedger"],
        ["StockChange", "StockChangeReason"],
    ],
    compact={"User", "Money"},
    default_max=6,
    max_methods={"Product": 9, "StockLedger": 8},
    edges=[
        ("Review", "Rating", "assoc", dict(m2="1")),
        ("Review", "User", "assoc", dict(m2="1", label="author")),
        ("Product", "Review", "comp", dict(m1="1", m2="0..*")),
        ("Product", "Category", "assoc", dict(m2="1")),
        ("Product", "Money", "assoc", dict(m2="1", label="price")),
        ("Product", "StockLedger", "comp", dict(m1="1", m2="1")),
        ("StockLedger", "StockChange", "comp", dict(m1="1", m2="0..*")),
        ("StockChange", "StockChangeReason", "assoc", dict(m2="1")),
    ],
)

SPECS["model_shopping"] = dict(
    rows=[
        ["Cart", "Order", "OrderStatus"],
        ["CartItem", "OrderItem", "Payment"],
        ["Product", "Money", "ShippingAddress", "PaymentStatus"],
    ],
    compact={"Product", "Money", "ShippingAddress"},
    edges=[
        ("Cart", "CartItem", "comp", dict(m1="1", m2="0..*")),
        ("CartItem", "Product", "assoc", dict(m2="1")),
        ("Order", "OrderItem", "comp", dict(m1="1", m2="1..*")),
        ("Order", "OrderStatus", "assoc", dict(m2="1")),
        ("Order", "Payment", "comp", dict(m1="1", m2="0..*")),
        ("Order", "ShippingAddress", "assoc", dict(m2="0..1")),
        ("OrderItem", "Money", "assoc", dict(m2="1")),
        ("Payment", "Money", "assoc", dict(m2="1")),
        ("Payment", "PaymentStatus", "assoc", dict(m2="1")),
    ],
)

SPECS["catalog_extension"] = dict(
    rows=[
        ["ProductCatalog", "ProductLookup"],
        ["ProductCatalogService"],
        ["StandardProductOrdering", "ProductOrdering", "CategoryLookup", "ProductRepository", "ProductFilter"],
        [None, "CategoryExistence", "ProductCriterion"],
        ["CategoryCriterion", "PriceRangeCriterion", "BrandCriterion", "MinimumRatingCriterion", "AvailableOnlyCriterion", "SearchTermCriterion"],
    ],
    compact={"ProductRepository", "ProductLookup", "CategoryLookup"},
    default_max=6,
    types_only=True,
    only={n: [] for n in ("CategoryCriterion", "PriceRangeCriterion", "BrandCriterion", "MinimumRatingCriterion",
                          "AvailableOnlyCriterion", "SearchTermCriterion")},
    edges=[
        ("ProductCatalogService", "ProductFilter", "dep", dict(label="filters by")),
        ("ProductCatalogService", "ProductOrdering", "assoc", dict(m2="0..*")),
        ("ProductCatalogService", "CategoryLookup", "assoc", dict(m2="1")),
        ("ProductCatalogService", "ProductRepository", "assoc", dict(m2="1")),
        ("ProductFilter", "ProductCriterion", "comp", dict(m1="1", m2="0..*")),
        ("ProductCriterion", "CategoryExistence", "dep"),
    ],
)


SPECS["service_account_features"] = dict(
    auto_assoc=True,
    rows=[
        ["ProfileService", "AddressService", "PasswordRecoveryService"],
        ["ProfileServiceImpl", "AddressServiceImpl", "PasswordRecoveryServiceImpl"],
        ["AccessGuard", "UserRepository", "AccountMaintenance", "AccountLookup", "RecoveryTokenRepository"],
    ],
    compact={"AccessGuard", "UserRepository", "AccountMaintenance", "AccountLookup", "RecoveryTokenRepository"},
    types_only=True,
    edges=[
        ("ProfileServiceImpl", "AccessGuard", "assoc"),
        ("ProfileServiceImpl", "AccountMaintenance", "assoc"),
        ("AddressServiceImpl", "AccessGuard", "assoc"),
        ("AddressServiceImpl", "UserRepository", "assoc"),
        ("PasswordRecoveryServiceImpl", "AccountLookup", "assoc"),
        ("PasswordRecoveryServiceImpl", "AccountMaintenance", "assoc"),
        ("PasswordRecoveryServiceImpl", "RecoveryTokenRepository", "assoc"),
    ],
)

SPECS["service_catalog_admin"] = dict(
    auto_assoc=True,
    rows=[
        ["ProductAdministration", "CategoryLookup", "CategoryService"],
        ["ProductAdministrationService", "CategoryServiceImpl"],
        ["ProductLookup", "AccessGuard", "ProductRepository", "CategoryRepository"],
    ],
    compact={"ProductLookup", "AccessGuard", "ProductRepository", "CategoryRepository"},
    types_only=True,
    edges=[
        ("ProductAdministrationService", "CategoryLookup", "assoc"),
        ("ProductAdministrationService", "ProductLookup", "assoc"),
        ("ProductAdministrationService", "AccessGuard", "assoc"),
        ("ProductAdministrationService", "ProductRepository", "assoc"),
        ("CategoryServiceImpl", "AccessGuard", "assoc"),
        ("CategoryServiceImpl", "CategoryRepository", "assoc"),
    ],
)

SPECS["service_stock_reviews"] = dict(
    auto_assoc=True,
    rows=[
        ["InventoryManagement", "StockKeeper", "ReviewService"],
        ["InventoryServiceImpl", "ReviewServiceImpl"],
        ["ProductLookup", "AccessGuard", "ProductRepository", "PurchaseHistory"],
    ],
    compact={"ProductLookup", "AccessGuard", "ProductRepository", "PurchaseHistory"},
    types_only=True,
    edges=[
        ("InventoryServiceImpl", "AccessGuard", "assoc"),
        ("InventoryServiceImpl", "ProductLookup", "assoc"),
        ("InventoryServiceImpl", "ProductRepository", "assoc"),
        ("ReviewServiceImpl", "AccessGuard", "assoc"),
        ("ReviewServiceImpl", "ProductLookup", "assoc"),
        ("ReviewServiceImpl", "ProductRepository", "assoc"),
        ("ReviewServiceImpl", "PurchaseHistory", "assoc"),
    ],
)


SPECS["payment_gateway"] = dict(
    rows=[
        ["TransactionOpener", "CardSubmitter", "PaymentResultPublisher"],
        ["CardPaymentGateway"],
        ["PaymentGateway", "PaymentResultListener"],
        ["AbstractPaymentGateway"],
        ["SimulatedPaymentGateway", "InstantApprovalGateway"],
    ],
    types_only=True,
    edges=[
        ("AbstractPaymentGateway", "PaymentResultListener", "assoc", dict(m2="0..1", label="listener")),
    ],
)


SPECS["cli_menus"] = dict(
    auto_assoc=True,
    rows=[
        ["ShopCli"],
        ["RoleMenu", "Menu", "ConsoleIO", "SessionState"],
        ["CustomerMenu", "GuestMenu", "ManagerMenu"],
        ["CartCommands", "OrderCommands", "ProfileCommands", "AuthCommands", "CatalogCommands",
         "ProductManagementCommands", "InventoryCommands", "OrderManagementCommands"],
    ],
    compact={"AuthCommands", "CartCommands", "OrderCommands", "ProfileCommands", "CatalogCommands",
             "ProductManagementCommands", "InventoryCommands", "OrderManagementCommands"},
    types_only=True,
    auto_skip={"ConsoleIO", "SessionState"},
    edges=[
        ("RoleMenu", "Menu", "dep", dict(label="builds")),
        ("ShopCli", "ConsoleIO", "assoc", dict(m2="1")),
        ("ShopCli", "SessionState", "assoc", dict(m2="1")),
        ("Menu", "ConsoleIO", "assoc", dict(m2="1")),
    ],
)

SPECS["cli_commands"] = dict(
    rows=[
        ["AuthCommands", "CatalogCommands", "CartCommands"],
        ["OrderCommands", "ProfileCommands", "AddressCommands"],
        ["ProductManagementCommands", "InventoryCommands", "OrderManagementCommands"],
    ],
    only={n: [] for n in ("AuthCommands", "CatalogCommands", "CartCommands", "OrderCommands", "ProfileCommands",
                          "AddressCommands", "ProductManagementCommands", "InventoryCommands",
                          "OrderManagementCommands")},
    edges=[
        ("CartCommands", "OrderCommands", "assoc"),
        ("ProfileCommands", "AddressCommands", "assoc"),
    ],
)

SPECS["cli_views"] = dict(
    rows=[
        ["ProductView", "CartView", "OrderView"],
        ["AccountView", "TextFormat", "Labels"],
    ],
    types_only=True,
    default_max=6,
    edges=[
        ("ProductView", "TextFormat", "dep"),
        ("CartView", "TextFormat", "dep"),
        ("OrderView", "TextFormat", "dep"),
        ("AccountView", "TextFormat", "dep"),
        ("OrderView", "Labels", "dep"),
        ("ProductView", "Labels", "dep"),
    ],
)

SPECS["composition_root"] = dict(
    auto_assoc=True,
    rows=[
        ["Main"],
        ["SampleDataLoader", "ShopServices", "ShopCli"],
        ["PaymentGateway", "PaymentCheck", "ProductOrdering"],
    ],
    compact={"PaymentGateway", "PaymentCheck", "ProductOrdering", "ShopCli"},
    types_only=True,
    edges=[
        ("Main", "ShopServices", "dep", dict(label="creates")),
        ("Main", "SampleDataLoader", "dep", dict(label="creates")),
        ("Main", "ShopCli", "dep", dict(label="creates")),
        ("ShopServices", "PaymentGateway", "assoc", dict(m2="1")),
        ("ShopServices", "PaymentCheck", "dep"),
        ("ShopServices", "ProductOrdering", "dep"),
    ],
)

SPECS["service_auth"] = dict(
    auto_assoc=True,
    rows=[
        ["Authenticator", "AccessGuard"],
        ["AuthServiceImpl"],
        ["AccountLookup", "SessionRepository"],
    ],
    compact={"AccountLookup", "SessionRepository"},
    types_only=True,
)

SPECS["service_users"] = dict(
    auto_assoc=True,
    rows=[
        ["AccountRegistration", "AccountLookup", "AccountMaintenance"],
        ["UserServiceImpl"],
        ["PasswordHasher", "UserRepository"],
        ["Pbkdf2PasswordHasher"],
    ],
    compact={"UserRepository"},
    types_only=True,
)

SPECS["service_cart"] = dict(
    auto_assoc=True,
    rows=[
        ["CartService", "CartProvider"],
        ["CartServiceImpl"],
        ["ProductLookup", "AccessGuard", "CartRepository"],
    ],
    compact={"ProductLookup", "AccessGuard", "CartRepository"},
    types_only=True,
)

SPECS["service_orders"] = dict(
    auto_assoc=True,
    rows=[
        ["OrderService", "OrderAdministration", "OrderLookup", "PurchaseHistory"],
        ["OrderServiceImpl"],
        ["CartProvider", "AccessGuard", "OrderRepository"],
    ],
    compact={"CartProvider", "AccessGuard", "OrderRepository"},
    types_only=True,
)

SPECS["payment_service"] = dict(
    auto_assoc=True,
    rows=[
        ["PaymentService"],
        ["PaymentServiceImpl"],
        ["AccessGuard", "OrderLookup", "StockKeeper", "CardPaymentGateway", "PaymentRepository", "OrderRepository"],
    ],
    compact={"AccessGuard", "OrderLookup", "StockKeeper", "CardPaymentGateway", "PaymentRepository", "OrderRepository"},
    types_only=True,
)

SPECS["payment_verification"] = dict(
    auto_assoc=True,
    rows=[
        ["PaymentResultListener"],
        ["PaymentResultHandler"],
        ["PaymentRepository", "OrderRepository", "StockKeeper", "PaymentCheck"],
        ["GatewayDeclinedCheck", "DuplicateResultCheck", "AmountMatchesCheck"],
    ],
    compact={"PaymentRepository", "OrderRepository", "StockKeeper"},
    types_only=True,
    edges=[
        ("PaymentResultHandler", "PaymentCheck", "comp", dict(m1="1", m2="1..*")),
    ],
)
