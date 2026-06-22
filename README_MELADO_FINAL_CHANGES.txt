Melado Final GUI Changes
========================

Updated screens/files:
- LoginView.java: redesigned first cover/login page with Melado cover image.
- DashboardView.java: redesigned dashboard, live stat cards, refresh button, improved hero banner.
- ProductView.java: added back button and unique product images per menu item.
- SalesView.java: added back button, unique product images in billing/POS, improved confirmation image.
- InventoryView.java: redesigned inventory screen with Johar/DHA/Gulberg branch buttons and separate stock/inventory value tables.
- ReportsView.java: redesigned reports screen with back button, report filters, improved table format and chart summary.
- OrdersView.java: redesigned orders screen with back button, branch filters, refreshed order metrics and better table format.
- UIHelper.java and styles.css: added shared back button, product image mapping, status badges, improved table/card styling.

Images:
- Added generated images for each menu item in src/main/resources/com/example/miems_gui/images.
- Added melado_cover.png for first/login screen and dashboard hero.

Order count update:
- Dashboard has a Refresh button and also reloads stats when the dashboard window receives focus again.
- Orders screen has Refresh Orders button and reloads order totals from the database.

Important database note:
- Your full Insertion.sql must be run because the app depends on username/password columns in Employee and branch_order_no in Orders.


Cashier selection update:
- Owner login goes directly to dashboard.
- Branch cashier logins now open cashier selection first.
- Run ADD_SECOND_CASHIERS_AND_LOGINS.sql in SSMS to add one extra cashier per branch.
