"""Generates K2636157-ClassDiagram.dia (Dia 0.97 XML, uncompressed) from the same model as the .puml file."""
import sys
from xml.sax.saxutils import escape

OUT = sys.argv[1]
P = "K2636157"

# ---------------------------------------------------------------- model
# attribute: (visibility, name, type, static)   visibility: + - # or ' ' (enum literal)
# operation: (visibility, name, return, [(param, type)], static, abstract)
CLASSES = {}
def cls(name, pkg, stereo="", abstract=False, attrs=(), ops=()):
    CLASSES[P + name] = dict(pkg=pkg, stereo=stereo, abstract=abstract, attrs=list(attrs), ops=list(ops))

def a(vis, name, typ="", static=False):
    return (vis, name, typ, static)

def o(vis, name, ret="", params=(), static=False, abstract=False):
    return (vis, name, ret, list(params), static, abstract)

K = lambda n: P + n
# ---- application / ui
cls("FreshMartApp", "freshmart", "Main", ops=[o("-", K("FreshMartApp")), o("+", "main", "void", [("args", "String[]")], static=True)])
cls("MainScreen", "ui", ops=[o("+", "open", "void")])
# ---- model
cls("Category", "model", "enumeration", attrs=[a(" ", "VEGETABLES"), a(" ", "FRUITS"), a(" ", "DAIRY"),
    a(" ", "HOUSEHOLD_ESSENTIALS"), a("-", "displayName", "String"), a("-", "idPrefix", "String")])
cls("StockStatus", "model", "enumeration", attrs=[a(" ", "IN_STOCK"), a(" ", "LOW_STOCK"), a(" ", "OUT_OF_STOCK")],
    ops=[o("+", "isOrderable", "boolean")])
cls("OrderStatus", "model", "enumeration", attrs=[a(" ", "PLACED"), a(" ", "OUT_FOR_DELIVERY"), a(" ", "DELIVERED"), a(" ", "CANCELLED")])
cls("TimeSlot", "model", "enumeration", attrs=[a(" ", "MORNING"), a(" ", "AFTERNOON"), a(" ", "EVENING"), a("-", "label", "String")])
cls("Product", "model", attrs=[a("+", "LOW_STOCK_THRESHOLD", "int = 5", True), a("-", "productId", "String"), a("-", "name", "String"),
    a("-", "category", K("Category")), a("-", "unitPrice", "BigDecimal"), a("-", "stockQuantity", "int"),
    a("-", "stockStatus", K("StockStatus"))],
    ops=[o("+", "setStockQuantity", "void", [("quantity", "int")]), o("+", "setStockStatus", "void", [("status", K("StockStatus"))]),
         o("+", "reduceStock", "void", [("quantity", "int")]), o("+", "increaseStock", "void", [("quantity", "int")])])
cls("Customer", "model", attrs=[a("-", "nic", "String"), a("-", "fullName", "String"), a("-", "contactNumber", "String"),
    a("-", "deliveryAddress", "String"), a("-", "email", "String")])
cls("OrderItem", "model", attrs=[a("-", "productId", "String"), a("-", "productName", "String"), a("-", "category", K("Category")),
    a("-", "unitPrice", "BigDecimal"), a("-", "quantity", "int")], ops=[o("+", "getLineTotal", "BigDecimal")])
cls("Order", "model", "Subject / Context", attrs=[a("-", "orderId", "int"), a("-", "deliveryDate", "LocalDate"),
    a("-", "placedAt", "LocalDateTime"), a("-", "items", "List<%s>" % K("OrderItem")), a("-", "state", K("OrderState")),
    a("-", "observers", "List<%s>" % K("OrderObserver"))],
    ops=[o("+", "getStatus", K("OrderStatus")), o("+", "getNextStatus", "Optional<%s>" % K("OrderStatus")),
         o("+", "advanceStatus", "void"), o("+", "cancel", "void"), o("+", "canCancel", "boolean"),
         o("+", "attach", "void", [("observer", K("OrderObserver"))]), o("+", "detach", "void", [("observer", K("OrderObserver"))]),
         o("+", "notifyObservers", "void")])
# ---- builder
cls("OrderBuilder", "builder", "Builder", attrs=[a("-", "orderId", "int"), a("-", "customer", K("Customer")),
    a("-", "items", "List<%s>" % K("OrderItem")), a("-", "deliveryDate", "LocalDate"), a("-", "timeSlot", K("TimeSlot")),
    a("-", "initialState", K("OrderState"))],
    ops=[o("+", "customer", K("OrderBuilder"), [("customer", K("Customer"))]),
         o("+", "addItem", K("OrderBuilder"), [("product", K("Product")), ("quantity", "int")]),
         o("+", "deliveryDate", K("OrderBuilder"), [("date", "LocalDate")]),
         o("+", "timeSlot", K("OrderBuilder"), [("slot", K("TimeSlot"))]),
         o("+", "initialState", K("OrderBuilder"), [("state", K("OrderState"))]),
         o("+", "build", K("Order"))])
# ---- observer
cls("OrderSubject", "observer", "interface", ops=[o("+", "attach", "void", [("observer", K("OrderObserver"))]),
    o("+", "detach", "void", [("observer", K("OrderObserver"))]), o("+", "notifyObservers", "void")])
cls("OrderObserver", "observer", "interface", ops=[o("+", "update", "void", [("order", K("Order"))])])
cls("CustomerNotifier", "observer", attrs=[a("-", "output", "Consumer<String>")], ops=[o("+", "update", "void", [("order", K("Order"))])])
# ---- state
ADV = o("+", "advance", K("OrderState"), [("order", K("Order"))])
CAN = o("+", "cancel", K("OrderState"), [("order", K("Order"))])
GET = o("+", "getStatus", K("OrderStatus"))
NXT = o("+", "getNextStatus", "Optional<%s>" % K("OrderStatus"))
CC = o("+", "canCancel", "boolean")
cls("OrderState", "state", "interface", ops=[GET, NXT, ADV, CAN, o("+", "canAdvance", "boolean"), CC])
cls("BaseOrderState", "state", abstract=True, ops=[o("+", "getStatus", K("OrderStatus"), abstract=True), NXT, ADV, CAN, CC])
cls("PlacedState", "state", ops=[GET, NXT, ADV, CAN, CC])
cls("OutForDeliveryState", "state", ops=[GET, NXT, ADV])
cls("DeliveredState", "state", ops=[GET])
cls("CancelledState", "state", ops=[GET])
# ---- strategy
cls("PricingStrategy", "strategy", "interface", ops=[o("+", "getDeliveryFee", "BigDecimal"), o("+", "getMinimumOrderValue", "BigDecimal"),
    o("+", "getDiscountRate", "BigDecimal"), o("+", "getTaxRate", "BigDecimal"),
    o("+", "calculateDiscount", "BigDecimal", [("subtotal", "BigDecimal")]), o("+", "calculateTax", "BigDecimal", [("amount", "BigDecimal")])])
cls("BasePricingStrategy", "strategy", abstract=True, attrs=[a("-", "deliveryFee", "BigDecimal"), a("-", "minimumOrderValue", "BigDecimal"),
    a("-", "discountRate", "BigDecimal"), a("-", "taxRate", "BigDecimal")])
for n in ("VegetablesPricingStrategy", "FruitsPricingStrategy", "DairyPricingStrategy", "HouseholdEssentialsPricingStrategy"):
    cls(n, "strategy", ops=[o("+", K(n))])          # constructor passes that category's Table 1 values
cls("PricingStrategyRegistry", "strategy", attrs=[a("-", "strategies", "EnumMap<%s, %s>" % (K("Category"), K("PricingStrategy")), True)],
    ops=[o("+", "forCategory", K("PricingStrategy"), [("category", K("Category"))], static=True)])
# ---- decorator
cls("Bill", "decorator", "interface", ops=[o("+", "getTotal", "BigDecimal"), o("+", "getCategoryAmounts", "Map<%s, BigDecimal>" % K("Category")),
    o("+", "getBreakdown", "List<%s>" % K("BillLine"))])
cls("BaseBill", "decorator", attrs=[a("-", "categoryAmounts", "EnumMap<%s, BigDecimal>" % K("Category")), a("-", "total", "BigDecimal")])
cls("BillDecorator", "decorator", abstract=True, attrs=[a("-", "wrappedBill", K("Bill")), a("-", "ownLines", "List<%s>" % K("BillLine")),
    a("-", "layerAmount", "BigDecimal")])
cls("DiscountDecorator", "decorator", attrs=[a("+", "DISCOUNT_THRESHOLD", "BigDecimal = 10000", True)])
cls("DeliveryFeeDecorator", "decorator")
cls("TaxDecorator", "decorator")
cls("BillFactory", "decorator", ops=[o("+", "createBill", K("Bill"), [("items", "List<%s>" % K("OrderItem"))], static=True)])
# ---- service
cls("ProductService", "service", attrs=[a("-", "products", "HashMap<String, %s>" % K("Product")),
    a("-", "lastIdNumbers", "EnumMap<%s, Integer>" % K("Category"))],
    ops=[o("+", "addProduct", K("Product"), [("name", "String"), ("category", K("Category")), ("unitPrice", "BigDecimal"), ("stockQuantity", "int")]),
         o("+", "updateProduct", "void", [("productId", "String"), ("name", "String"), ("category", K("Category")), ("unitPrice", "BigDecimal")]),
         o("+", "removeProduct", K("Product"), [("productId", "String")]), o("+", "findById", K("Product"), [("productId", "String")]),
         o("+", "searchByName", "List<%s>" % K("Product"), [("text", "String")]),
         o("+", "getByCategory", "List<%s>" % K("Product"), [("category", K("Category"))])])
cls("CustomerService", "service", attrs=[a("-", "customers", "HashMap<String, %s>" % K("Customer"))],
    ops=[o("+", "register", K("Customer"), [("nic", "String"), ("fullName", "String"), ("contactNumber", "String"), ("deliveryAddress", "String"), ("email", "String")]),
         o("+", "login", K("Customer"), [("nic", "String")]),
         o("+", "updateAccount", "void", [("customer", K("Customer")), ("fullName", "String"), ("contactNumber", "String"), ("deliveryAddress", "String"), ("email", "String")])])
cls("OrderService", "service", attrs=[a("-", "orders", "ArrayList<%s>" % K("Order")), a("-", "nextOrderId", "int")],
    ops=[o("+", "placeOrder", K("Order"), [("customer", K("Customer")), ("cart", "Map<%s, Integer>" % K("Product")), ("deliveryDate", "LocalDate"), ("timeSlot", K("TimeSlot"))]),
         o("+", "cancelOrder", "void", [("customer", K("Customer")), ("orderId", "int")]),
         o("+", "advanceOrderStatus", "void", [("orderId", "int")]),
         o("+", "changeOrderStatus", "void", [("orderId", "int"), ("target", K("OrderStatus"))]),
         o("+", "getOrdersFor", "List<%s>" % K("Order"), [("customer", K("Customer"))])])
cls("InvoiceService", "service", ops=[o("+", "calculateBill", K("Bill"), [("order", K("Order"))]), o("+", "formatInvoice", "String", [("order", K("Order"))])])
cls("SampleDataLoader", "service", ops=[o("+", "load", "void", [("products", K("ProductService")), ("customers", K("CustomerService")), ("orders", K("OrderService"))], static=True)])

# ---------------------------------------------------------------- relationships
# (kind, from, to, label, multiplicity_from, multiplicity_to, aggregate_on_from)
# generalization/realization: from = parent/interface, to = child
REL = []
def rel(kind, f, t, label="", mf="", mt="", agg=0):
    REL.append((kind, K(f), K(t), label, mf, mt, agg))

for t in ("ProductService", "CustomerService", "OrderService", "InvoiceService", "CustomerNotifier", "MainScreen"):
    rel("dep", "FreshMartApp", t, "creates")
rel("dep", "FreshMartApp", "SampleDataLoader", "loads sample data")
rel("assoc", "Order", "OrderItem", "contains", "1", "1..*", agg=2)
rel("assoc", "Order", "Customer", "placed by", "0..*", "1")
rel("assoc", "Order", "TimeSlot", "", "", "1")
rel("assoc", "OrderItem", "Product", "refers to", "0..*", "1")
rel("assoc", "Product", "Category", "", "", "1")
rel("assoc", "Product", "StockStatus", "", "", "1")
rel("real", "OrderSubject", "Order")
rel("real", "OrderObserver", "CustomerNotifier")
rel("assoc", "Order", "OrderObserver", "notifies", "1", "0..*", agg=1)
rel("assoc", "Order", "OrderState", "current state", "1", "1")
rel("real", "OrderState", "BaseOrderState")
for s in ("PlacedState", "OutForDeliveryState", "DeliveredState", "CancelledState"):
    rel("gen", "BaseOrderState", s)
rel("dep", "OrderState", "OrderStatus", "returns")
rel("dep", "OrderBuilder", "Order", "creates")
rel("dep", "OrderBuilder", "PricingStrategyRegistry", "checks minimum order")
rel("real", "PricingStrategy", "BasePricingStrategy")
for s in ("VegetablesPricingStrategy", "FruitsPricingStrategy", "DairyPricingStrategy", "HouseholdEssentialsPricingStrategy"):
    rel("gen", "BasePricingStrategy", s)
rel("assoc", "PricingStrategyRegistry", "PricingStrategy", "one per category", "1", "4", agg=1)
rel("real", "Bill", "BaseBill")
rel("real", "Bill", "BillDecorator")
rel("assoc", "BillDecorator", "Bill", "wraps", "0..*", "1", agg=1)
for s in ("DiscountDecorator", "DeliveryFeeDecorator", "TaxDecorator"):
    rel("gen", "BillDecorator", s)
    rel("dep", s, "PricingStrategyRegistry")
rel("dep", "BillFactory", "Bill", "creates")
rel("assoc", "ProductService", "Product", "manages", "1", "0..*", agg=1)
rel("assoc", "CustomerService", "Customer", "manages", "1", "0..*", agg=1)
rel("assoc", "OrderService", "Order", "manages", "1", "0..*", agg=1)
rel("assoc", "OrderService", "OrderObserver", "customerNotifier", "", "1")
rel("dep", "OrderService", "OrderBuilder", "uses")
rel("dep", "InvoiceService", "BillFactory", "uses")
for s in ("ProductService", "CustomerService", "OrderService"):
    rel("dep", "SampleDataLoader", s)

# ---------------------------------------------------------------- layout
PACKAGES = {  # name: (title, fill colour, rows of classes)
    "freshmart": ("freshmart <<Application>>", "#FFFDE7", [["FreshMartApp"]]),
    "ui": ("ui", "#EDE7F6", [["MainScreen"]]),
    "service": ("service", "#ECEFF1", [["ProductService", "CustomerService"], ["OrderService", "InvoiceService"], ["SampleDataLoader"]]),
    "model": ("model", "#F1F8E9", [["Category", "StockStatus", "OrderStatus", "TimeSlot"], ["Product", "Customer"], ["OrderItem", "Order"]]),
    "builder": ("builder <<Builder>>", "#E3F2FD", [["OrderBuilder"]]),
    "observer": ("observer <<Observer>>", "#FFF3E0", [["OrderSubject", "OrderObserver"], ["CustomerNotifier"]]),
    "state": ("state <<State>>", "#F3E5F5", [["OrderState"], ["BaseOrderState"], ["PlacedState", "OutForDeliveryState"], ["DeliveredState", "CancelledState"]]),
    "strategy": ("strategy <<Strategy>>", "#E0F7FA", [["PricingStrategy", "PricingStrategyRegistry"], ["BasePricingStrategy"],
                 ["VegetablesPricingStrategy", "FruitsPricingStrategy"], ["DairyPricingStrategy", "HouseholdEssentialsPricingStrategy"]]),
    "decorator": ("decorator <<Decorator>>", "#FCE4EC", [["Bill", "BillFactory"], ["BaseBill", "BillDecorator"],
                  ["DiscountDecorator", "DeliveryFeeDecorator", "TaxDecorator"]]),
}
PACKAGE_ROWS = [["freshmart", "ui", "service", "builder"], ["observer", "model"], ["state", "strategy"], ["decorator"]]
CHAR_W, LINE_H = 0.5, 0.8          # Dia default UML font: 0.8 cm monospace
WRAP = 48                          # long operation signatures wrap after this many characters
GAP_X, GAP_Y, PAD, PAD_TOP, PKG_GAP = 2.0, 3.0, 1.5, 2.5, 4.0

def attr_text(at):
    vis, name, typ, _ = at
    return ("" if vis == " " else vis) + name + (": " + typ if typ else "")

def op_text(op):
    vis, name, ret, params, _, _ = op
    return vis + name + "(" + ", ".join("%s: %s" % p for p in params) + ")" + (": " + ret if ret else "")

def size(c):
    name = P + c if not c.startswith(P) else c
    d = CLASSES[name]
    lines = [name] + [attr_text(x) for x in d["attrs"]] + [op_text(x)[:WRAP] for x in d["ops"]]
    if d["stereo"]:
        lines.append("<<%s>>" % d["stereo"])
    width = max(len(s) for s in lines) * CHAR_W + 1.0
    op_lines = sum(-(-len(op_text(x)) // WRAP) for x in d["ops"])
    height = 1.6 + (LINE_H if d["stereo"] else 0) + max(1, len(d["attrs"])) * LINE_H + max(1, op_lines) * LINE_H + 0.4
    return width, height

BOX = {}        # class name -> (x, y, w, h)
PKG_BOX = {}
y = 0.0
for prow in PACKAGE_ROWS:
    x = 0.0
    row_h = 0.0
    for pkg in prow:
        title, colour, rows = PACKAGES[pkg]
        cy = y + PAD_TOP
        pw = 0.0
        for r in rows:
            cx = x + PAD
            rh = 0.0
            for c in r:
                w, h = size(c)
                BOX[K(c)] = (cx, cy, w, h)
                cx += w + GAP_X
                rh = max(rh, h)
            pw = max(pw, cx - GAP_X - x + PAD)
            cy += rh + GAP_Y
        ph = cy - GAP_Y - y + PAD
        PKG_BOX[pkg] = (x, y, pw, ph, title, colour)
        x += pw + PKG_GAP
        row_h = max(row_h, ph)
    y += row_h + PKG_GAP

# ---------------------------------------------------------------- XML writers
def s(v):
    return "<dia:string>#%s#</dia:string>" % escape(v)

def attr(name, inner):
    return '<dia:attribute name="%s">%s</dia:attribute>' % (name, inner)

def b(v):
    return '<dia:boolean val="%s"/>' % ("true" if v else "false")

VIS = {"+": 0, "-": 1, "#": 2, " ": 3}
out = []
oid = [0]
IDS = {}

def next_id():
    i = "O%d" % oid[0]
    oid[0] += 1
    return i

def write_package(pkg):
    x, y0, w, h, title, colour = PKG_BOX[pkg]
    out.append('<dia:object type="UML - LargePackage" version="0" id="%s">' % next_id())
    out.append(attr("obj_pos", '<dia:point val="%.2f,%.2f"/>' % (x, y0)))
    out.append(attr("obj_bb", '<dia:rectangle val="%.2f,%.2f;%.2f,%.2f"/>' % (x, y0 - 1, x + w, y0 + h)))
    out.append(attr("elem_corner", '<dia:point val="%.2f,%.2f"/>' % (x, y0)))
    out.append(attr("elem_width", '<dia:real val="%.2f"/>' % w))
    out.append(attr("elem_height", '<dia:real val="%.2f"/>' % h))
    out.append(attr("line_colour", '<dia:color val="#90a4ae"/>'))
    out.append(attr("fill_colour", '<dia:color val="%s"/>' % colour.lower()))
    out.append(attr("text_colour", '<dia:color val="#37474f"/>'))
    out.append(attr("stereotype", s("")))
    out.append(attr("name", s(title)))
    out.append("</dia:object>")

def write_class(name):
    d = CLASSES[name]
    x, y0, w, h = BOX[name]
    i = next_id()
    IDS[name] = i
    fill = PACKAGES[d["pkg"]][1].lower()
    out.append('<dia:object type="UML - Class" version="0" id="%s">' % i)
    out.append(attr("obj_pos", '<dia:point val="%.2f,%.2f"/>' % (x, y0)))
    out.append(attr("obj_bb", '<dia:rectangle val="%.2f,%.2f;%.2f,%.2f"/>' % (x, y0, x + w, y0 + h)))
    out.append(attr("elem_corner", '<dia:point val="%.2f,%.2f"/>' % (x, y0)))
    out.append(attr("elem_width", '<dia:real val="%.2f"/>' % w))
    out.append(attr("elem_height", '<dia:real val="%.2f"/>' % h))
    out.append(attr("name", s(name)))
    out.append(attr("stereotype", s(d["stereo"])))
    out.append(attr("comment", s("")))
    out.append(attr("abstract", b(d["abstract"])))
    out.append(attr("suppress_attributes", b(False)))
    out.append(attr("suppress_operations", b(False)))
    out.append(attr("visible_attributes", b(True)))
    out.append(attr("visible_operations", b(True)))
    out.append(attr("visible_comments", b(False)))
    out.append(attr("wrap_operations", b(True)))
    out.append(attr("wrap_after_char", '<dia:int val="%d"/>' % WRAP))
    out.append(attr("line_color", '<dia:color val="#2e7d32"/>'))
    out.append(attr("fill_color", '<dia:color val="#ffffff"/>'))
    out.append(attr("text_color", '<dia:color val="#000000"/>'))
    out.append('<dia:attribute name="attributes">')
    for vis, an, typ, static in d["attrs"]:
        value = ""
        if " = " in typ:
            typ, value = typ.split(" = ", 1)
        out.append('<dia:composite type="umlattribute">')
        out.append(attr("name", s(an)) + attr("type", s(typ)) + attr("value", s(value)) + attr("comment", s("")))
        out.append(attr("visibility", '<dia:enum val="%d"/>' % VIS[vis]) + attr("abstract", b(False)) + attr("class_scope", b(static)))
        out.append("</dia:composite>")
    out.append("</dia:attribute>")
    out.append('<dia:attribute name="operations">')
    for vis, on, ret, params, static, abstract in d["ops"]:
        out.append('<dia:composite type="umloperation">')
        out.append(attr("name", s(on)) + attr("stereotype", s("")) + attr("type", s(ret)) + attr("comment", s("")))
        out.append(attr("visibility", '<dia:enum val="%d"/>' % VIS[vis]) + attr("abstract", b(abstract)))
        out.append(attr("inheritance_type", '<dia:enum val="%d"/>' % (0 if abstract else 2)))
        out.append(attr("query", b(False)) + attr("class_scope", b(static)))
        out.append('<dia:attribute name="parameters">')
        for pn, pt in params:
            out.append('<dia:composite type="umlparameter">' + attr("name", s(pn)) + attr("type", s(pt)) + attr("value", s(""))
                       + attr("comment", s("")) + attr("kind", '<dia:enum val="0"/>') + "</dia:composite>")
        out.append("</dia:attribute>")
        out.append("</dia:composite>")
    out.append("</dia:attribute>")
    out.append(attr("template", b(False)))
    out.append('<dia:attribute name="templates"/>')
    out.append("</dia:object>")

# Dia UML class connection points: 0 NW, 1 N, 2 NE, 3 W, 4 E, 5 SW, 6 S, 7 SE
def anchors(f, t):
    fx, fy, fw, fh = BOX[f]
    tx, ty, tw, th = BOX[t]
    if ty >= fy + fh:                       # target below
        return 6, (fx + fw / 2, fy + fh), 1, (tx + tw / 2, ty), True
    if ty + th <= fy:                       # target above
        return 1, (fx + fw / 2, fy), 6, (tx + tw / 2, ty + th), True
    if tx >= fx + fw:                       # target to the right
        return 4, (fx + fw, fy + fh / 2), 3, (tx, ty + th / 2), False
    return 3, (fx, fy + fh / 2), 4, (tx + tw, ty + th / 2), False

def write_rel(kind, f, t, label, mf, mt, agg):
    cf, (x1, y1), ct, (x2, y2), vertical = anchors(f, t)
    if vertical:
        ym = (y1 + y2) / 2
        pts, orient = [(x1, y1), (x1, ym), (x2, ym), (x2, y2)], [1, 0, 1]
    else:
        xm = (x1 + x2) / 2
        pts, orient = [(x1, y1), (xm, y1), (xm, y2), (x2, y2)], [0, 1, 0]
    dia_type = {"gen": ("UML - Generalization", 1), "real": ("UML - Realizes", 1),
                "dep": ("UML - Dependency", 1), "assoc": ("UML - Association", 2)}[kind]
    out.append('<dia:object type="%s" version="%d" id="%s">' % (dia_type[0], dia_type[1], next_id()))
    out.append(attr("obj_pos", '<dia:point val="%.2f,%.2f"/>' % pts[0]))
    out.append(attr("obj_bb", '<dia:rectangle val="%.2f,%.2f;%.2f,%.2f"/>' % (min(x1, x2) - 1, min(y1, y2) - 1, max(x1, x2) + 1, max(y1, y2) + 1)))
    out.append(attr("orth_points", "".join('<dia:point val="%.2f,%.2f"/>' % p for p in pts)))
    out.append(attr("orth_orient", "".join('<dia:enum val="%d"/>' % v for v in orient)))
    out.append(attr("orth_autoroute", b(True)))
    out.append(attr("line_colour", '<dia:color val="#37474f"/>'))
    out.append(attr("text_colour", '<dia:color val="#000000"/>'))
    if kind == "assoc":
        out.append(attr("name", s(label)))
        out.append(attr("direction", '<dia:enum val="0"/>'))
        out.append(attr("show_direction", b(False)))
        out.append(attr("assoc_type", '<dia:enum val="%d"/>' % agg))
        ends = ""
        for mult, aggregate, arrow in ((mf, agg, False), (mt, 0, agg == 0)):
            ends += ("<dia:composite>" + attr("role", s("")) + attr("multiplicity", s(mult)) + attr("arrow", b(arrow))
                     + attr("aggregate", '<dia:enum val="%d"/>' % aggregate) + attr("visibility", '<dia:enum val="3"/>') + "</dia:composite>")
        out.append(attr("ends", ends))
    else:
        out.append(attr("name", s(label if kind == "dep" and " " in label else "")))
        out.append(attr("stereotype", s(label if kind == "dep" and " " not in label else "")))
        if kind == "dep":
            out.append(attr("draw_arrow", b(True)))
    out.append("<dia:connections>")
    out.append('<dia:connection handle="0" to="%s" connection="%d"/>' % (IDS[f], cf))
    out.append('<dia:connection handle="1" to="%s" connection="%d"/>' % (IDS[t], ct))
    out.append("</dia:connections>")
    out.append("</dia:object>")

total_w = max(px + pw for px, _, pw, _, _, _ in PKG_BOX.values())
out.append('<?xml version="1.0" encoding="UTF-8"?>')
out.append('<dia:diagram xmlns:dia="http://www.lysator.liu.se/~alla/dia/">')
out.append("<dia:diagramdata>" + attr("background", '<dia:color val="#ffffff"/>') + "</dia:diagramdata>")
out.append('<dia:layer name="Background" visible="true" active="true">')
# title
out.append('<dia:object type="Standard - Text" version="1" id="%s">' % next_id())
out.append(attr("obj_pos", '<dia:point val="0,-2"/>'))
out.append(attr("text", '<dia:composite type="text">' + attr("string", s("FreshMart Grocery Delivery System - Class Diagram (K2636157)"))
                + attr("font", '<dia:font family="sans" style="80" name="Helvetica-Bold"/>') + attr("height", '<dia:real val="1.4"/>')
                + attr("pos", '<dia:point val="0,-2"/>') + attr("color", '<dia:color val="#000000"/>')
                + attr("alignment", '<dia:enum val="0"/>') + "</dia:composite>"))
out.append("</dia:object>")
for pkg in PACKAGES:                     # packages first, so they are drawn behind the classes
    write_package(pkg)
for name in CLASSES:
    write_class(name)
for r in REL:
    write_rel(*r)
out.append("</dia:layer>")
out.append("</dia:diagram>")

xml = "\n".join(out)
with open(OUT, "w", encoding="utf-8") as fh:
    fh.write(xml)
print("classes:", len(CLASSES), "relationships:", len(REL), "canvas width: %.0f cm" % total_w)
