# FreshMart Grocery Delivery System

A command-line grocery delivery system written in Java 17 with Maven.
Menus are controlled with the **UP / DOWN** arrow keys and **ENTER** (JLine 3).
All data is kept in memory (Java collections) and sample data is loaded at start-up.

---

## 1. Requirements

| Tool  | Version                                                                      |
|-------|------------------------------------------------------------------------------|
| JDK   | 17 or newer (`java -version`)                                                |
| Maven | Not needed: the included Maven Wrapper (`mvnw` / `mvnw.cmd`) downloads it    |

---

## 2. How to build and run

### Quickest way (Windows): `run.bat`

Double-click **`run.bat`** in the project folder, or run it from cmd / PowerShell.
It builds the project the first time (no Maven install needed), then starts the app in a
real console window, so the arrow keys work.

```powershell
.\run.bat            # build if needed, then start with arrow-key menus
.\run.bat --simple   # number menus instead of arrow keys
.\run.bat --build    # rebuild first (use after changing the code)
```

### Manual build

Open a **real terminal** (Windows Terminal, PowerShell, cmd, macOS Terminal, Linux shell) in the project folder.

```powershell
# Windows
.\mvnw.cmd clean package
java -jar target\freshmart-delivery-1.0.0.jar
```

```bash
# macOS / Linux
./mvnw clean package
java -jar target/freshmart-delivery-1.0.0.jar
```

`package` also runs all the unit tests. To build without them, add `-DskipTests`.

> If `clean` fails with "Failed to delete ...\target\...", OneDrive or an open IDE is locking the
> folder. Run `.\mvnw.cmd package` without `clean`, or pause OneDrive syncing.

### Run the tests only

```powershell
.\mvnw.cmd test
```

### Important: use a real terminal for the arrow keys

IDE consoles (IntelliJ **Run** window, Eclipse console, VS Code **Debug Console**) are not
real terminals. They cannot send arrow-key presses to the program, and they do not
understand clear-screen codes. When the app finds such a console, it automatically
switches to **number menus** (type `1`, `2`, `3`... and press ENTER).

To get arrow-key menus, build in the IDE if you like, then run the jar from the
**IntelliJ Terminal tab** or an external terminal:

```powershell
java -jar target\freshmart-delivery-1.0.0.jar
```

To force number menus in any terminal, add `--simple`:

```powershell
java -jar target\freshmart-delivery-1.0.0.jar --simple
```

### Login details (sample data)

| Role     | How to log in                                     |
|----------|---------------------------------------------------|
| Admin    | Password `admin123`                               |
| Customer | NIC `200012345678` (Nimal Perera, order #1001 Placed)          |
| Customer | NIC `951234567V` (Kamala Silva, order #1002 Out for Delivery) |

### Keys

| Key | Arrow-key menus | Number menus |
|---|---|---|
| Move | UP / DOWN | - |
| Select | ENTER (or press 1-9 to jump to an option) | type the number + ENTER |
| **Go back** | press **#** | type **#** + ENTER |

**`#` is the go back key everywhere**: in every menu and in every typed field (login, password,
forms, search). In a menu it picks the last option (Back / Logout / Cancel / No). On the main menu
it asks "Exit FreshMart - Are You Sure?" first, because all data is lost when the program closes.

### Input tips

* In a form, type **#** in any field to go back. A required field left empty is asked again.
* In update forms, press ENTER on an empty field to **keep** the current value.
* Errors never stop the program. A failed action is shown in a red panel, and a completed action in a green one:

```
+------------------------------------------------------------+
| ERROR - Order not placed                                   |
+------------------------------------------------------------+
| Reason: Fruits subtotal LKR 900.00 is below the minimum    |
|         order value of LKR 2,500.00 for Fruits.            |
+------------------------------------------------------------+
```

* A wrong value inside a form shows a short red line, such as `[!] Contact number must contain exactly 10 digits only.`,
  and the same field is asked again.
* Order notifications are shown in cyan: `[NOTIFICATION] To: email. Order #id is now STATE.`
* Colours appear in real terminals only; IDE consoles show the same screens without colour.

### Colour theme (`ui/Theme.java`)

| Element | Colour |
|---|---|
| Title boxes, brand | Green |
| Selected-option bar | Black text on bright white |
| Titles | Bold bright white |
| Form labels, option numbers, table headers | Cyan |
| Hints, key legend, status line, Back / Logout / Exit | Grey |
| Stock status | In Stock green, Low Stock yellow, Out of Stock red |
| Order status | Placed cyan, Out for Delivery yellow, Delivered green, Cancelled red |
| Success / error panels | Green / red |
| Notifications | Bright blue |
| Invoice final payable amount | Bold green |

All colours are defined in one class, so the palette can be changed in one place.

---

## 3. Features and menu structure

```
Main Menu
├── Admin  (password)
│   ├── Products  - Add product (ID generated automatically) / Update product details / Remove product
│   ├── Stock     - View inventory by category / View stock alerts / Update stock quantity / Update stock status
│   └── Orders    - View all orders / View order invoice / Update order status (pick an order, then pick any status)
├── Customer
│   ├── Log in with NIC / Register
│   └── Customer Menu
│       ├── Shop        - Browse products by category / Search products (by name or Product ID)
│       ├── My Orders   - Place delivery order / Order history and invoices / Cancel an order
│       └── My Account  - View my details / Update my account
└── Exit
```

**Primary keys**

| Entity   | Key        | How it is created |
|----------|------------|-------------------|
| Product  | Product ID | **Generated automatically**: category prefix + 3-digit number (`VEG001`, `FRU001`, `DAI001`, `HOU001`). The admin sees the new ID before saving. |
| Order    | Order No.  | **Generated automatically**: starts at `#1001` and goes up by one. |
| Customer | NIC        | Entered by the customer (a real-world unique ID); checked for format and uniqueness. |

**Invoice:** customer details, items (ID, name, category, unit price, quantity, line total),
product total, discount, delivery fee, tax (each with a per-category breakdown) and final payable amount.

---

## 4. Business rules

### Category rules (Table 1)

| Category             | Delivery fee | Minimum order | Discount | Tax |
|----------------------|-------------:|--------------:|---------:|----:|
| Vegetables           |          300 |         2,000 |       5% |  5% |
| Fruits               |          350 |         2,500 |       5% |  5% |
| Dairy                |          400 |         3,000 |       8% |  8% |
| Household Essentials |          500 |         4,000 |      10% | 10% |

### Order rules

1. An order can only be placed if all selected products are In Stock.
2. An order must have at least one product.
3. The customer must choose a delivery date and a time slot.
4. Same-day delivery is not allowed; the date must be tomorrow or later.
5. A customer can cancel only before the order is Out for Delivery.

### Bill steps (in this exact order)

1. Product total = sum of (unit price x quantity)
2. Apply the category discount if the order is over LKR 10,000
3. Add the delivery fee
4. Add tax by product category
5. Final payable amount

All money uses `BigDecimal`, rounded to 2 decimals with `HALF_UP`.

**Worked example:** Vegetables 6,000 + Dairy 5,000

| Step          | Calculation                              | Amount     |
|---------------|------------------------------------------|-----------:|
| Product total | 6,000 + 5,000                            | 11,000.00  |
| Discount      | 11,000 > 10,000, so 5% x 6,000 + 8% x 5,000 | -700.00 |
| Delivery fee  | 300 + 400                                | 700.00     |
| Tax           | 5% x 5,700 + 8% x 4,600                  | 653.00     |
| **Final**     |                                          | **11,653.00** |

---

## 5. Assumptions

1. Order statuses are **Placed, Out for Delivery, Delivered, Cancelled**.
2. **Low Stock** and **Out of Stock** products cannot be ordered.
3. The requested quantity cannot be more than the stock quantity.
4. Stock goes **down** when an order is placed and goes back **up** when it is cancelled.
5. Time slots: **09:00 AM - 12:00 PM**, **12:00 PM - 03:00 PM**, **03:00 PM - 06:00 PM**.
6. A customer can cancel only while the order is **Placed**.
7. Mixed-category orders:
   * the subtotal is worked out per category;
   * the LKR 10,000 discount check uses the **whole order** product total (strictly *more than* 10,000);
   * if it passes, each category subtotal gets its **own** discount rate;
   * the delivery fee is charged **once per category** in the order;
   * tax is worked out **per category on the discounted amount**;
   * **no tax** is charged on the delivery fee.
8. The minimum order value is checked on **each category subtotal**. If any category is below its
   minimum, the order is rejected with a clear message.
9. Customer login is by **NIC only**. Admin login is a fixed password in code (`admin123`).
10. The admin can move an order forward (Placed -> Out for Delivery -> Delivered), which shows the
    State and Observer patterns working.

### Extra implementation decisions

11. **NIC format:** 9 digits followed by `V` or `X` (old format) **or** 12 digits (new format).
    It is stored in upper case.
12. **Contact number:** exactly 10 digits, numbers only (for example `0771234567`).
13. **Email:** basic `name@domain.tld` check, stored in lower case.
14. **Stock status** is worked out again every time the quantity changes:
    `0` = Out of Stock, `1-5` = Low Stock, `6+` = In Stock. The admin can still set a status by hand
    (for example, mark an item Out of Stock for a quality problem); the next quantity change works
    the status out again.
15. **Order items** keep a copy of the product name, category and price at order time, so later
    product edits do not change old invoices.
16. Discount and tax are rounded per category, then added up.
17. Order numbers start at **1001**. A rejected order does not use up a number.
18. Adding the same product to the cart twice adds to its quantity.
19. **Product IDs are generated automatically** from the category prefix (VEG, FRU, DAI, HOU) and a
    counter per category. The counter never goes down, so the ID of a removed product is never
    reused. If a product's category is changed later, it keeps its original ID, because a primary
    key must not change.

---

## 6. Where each design pattern lives

| Pattern       | Package     | Key classes |
|---------------|-------------|-------------|
| **Builder**   | `builder`   | `OrderBuilder`: `customer()`, `addItem()`, `deliveryDate()`, `timeSlot()`, `initialState()`, `build()`. `build()` checks every order rule and throws `OrderValidationException`. |
| **Observer**  | `observer`  | `OrderSubject` (subject interface), `OrderObserver` (observer interface), `CustomerNotifier` (concrete observer). `model.Order` implements `OrderSubject` and notifies on every status change. |
| **Strategy**  | `strategy`  | `PricingStrategy` (interface), `BasePricingStrategy` (abstract), `VegetablesPricingStrategy`, `FruitsPricingStrategy`, `DairyPricingStrategy`, `HouseholdEssentialsPricingStrategy`, `PricingStrategyRegistry` (`EnumMap`). Billing never uses if-else or switch on category. |
| **State**     | `state`     | `OrderState` (interface), `BaseOrderState` (abstract, refuses by default), `PlacedState`, `OutForDeliveryState`, `DeliveredState`, `CancelledState`. `model.Order` is the context. |
| **Decorator** | `decorator` | `Bill` (component), `BaseBill` (product total), `BillDecorator` (abstract decorator), `DiscountDecorator`, `DeliveryFeeDecorator`, `TaxDecorator`, `BillLine`, `BillFactory` (wraps the layers in the required order). |

**Adding a new category** needs: one enum constant in `model.Category`, one new strategy class, and
one `register(...)` line in `PricingStrategyRegistry`. No billing code changes.

---

## 7. OOP and data structures

| Concept / structure | Where | Why |
|---|---|---|
| Encapsulation | All model classes | Private fields; setters validate, so objects are never invalid |
| Inheritance | `BasePricingStrategy`, `BaseOrderState`, `BillDecorator`, `Screen`, exception hierarchy | Shared behaviour written once |
| Polymorphism | `PricingStrategy`, `OrderState`, `Bill`, `OrderObserver` | Callers use the interface; the object decides the behaviour |
| Abstraction | Interfaces and abstract classes above | Callers do not depend on concrete classes |
| `HashMap<String, Product>` | `ProductService` | O(1) lookup, update and remove by Product ID |
| `EnumMap<Category, Integer>` | `ProductService` | Last Product ID number used per category, for automatic ID generation |
| `HashMap<String, Customer>` | `CustomerService` | O(1) login by NIC; NIC must be unique |
| `ArrayList<Order>` | `OrderService` | Keeps orders in the order they were placed, which is how history is shown |
| `ArrayList<OrderItem>` | `Order`, `OrderBuilder` | Keeps items in the order they were added, which is how the invoice prints them |
| `EnumMap<Category, PricingStrategy>` | `PricingStrategyRegistry` | Array-backed map for enum keys: fast and compact |
| `EnumMap<Category, BigDecimal>` | `BaseBill`, `DiscountDecorator` | Per-category amounts, always in the same order on the invoice |

---

## 8. Project structure

```
src/main/java/com/freshmart/
  FreshMartApp.java   entry point: creates the services, loads sample data, starts the menus
  model/              Product, Customer, Order, OrderItem + enums (Category, StockStatus, OrderStatus, TimeSlot)
  service/            ProductService, CustomerService, OrderService, InvoiceService, SampleDataLoader
  builder/            Builder pattern
  observer/           Observer pattern
  strategy/           Strategy pattern
  state/              State pattern
  decorator/          Decorator pattern
  ui/                 ConsoleIO, MenuSelector, Screen + screens (Main, Admin, Customer, Browse, Order, OrderHistory)
  exception/          FreshMartException + specific exceptions
  util/               InputValidator, MoneyUtil, TextUtil
src/test/java/com/freshmart/
  strategy/PricingStrategyTest     Table 1 values, discount and tax maths, rounding
  decorator/BillDecoratorTest      11,653 example, discount threshold, one fee per category, layer order
  builder/OrderBuilderTest         every order rule
  state/OrderStateTest             allowed and refused transitions
  observer/OrderObserverTest       notification format, every change announced, attach / detach
  service/ServiceTest              stock changes, NIC rules, search, invoice
```
