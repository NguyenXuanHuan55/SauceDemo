# Checkout

Built from the tests with [SauceDemo_TestCases.xlsx](SauceDemo_TestCases.xlsx), which has more columns.

**Before each test case:** standard_user is logged in, on the products page, with an empty cart.

| ID | Title | Priority | Steps | Test data | Expected result | Status |
|---|---|---|---|---|---|---|
| CK-001 | The first name, the last name and the postal code are required | High | 1. Go to the checkout with one product<br>2. Leave fields empty<br>3. Click Continue | All empty; no first name; no last name; no postal code | The message names the first missing field and the page stays | Pass |
| CK-002 | The error message can be closed and what was typed is kept | Low | 1. Leave the postal code empty and click Continue<br>2. Close the message | Anna, Tester | The message is gone, the first name and the last name are kept | Pass |
| CK-003 | Cancel on the information page goes back to the cart, which is kept | Medium | 1. Go to the checkout with two products<br>2. Click Cancel | Backpack, Onesie | The cart opens with the same two products | Pass |
| CK-004 | The overview shows the products, the payment and the shipping | Medium | 1. Go to the overview with two products | Backpack, red T-shirt | The two products, the payment "SauceCard #31337" and the shipping "Free Pony Express Delivery!" are shown | Pass |
| CK-005 | The total is the prices of the products plus 8 % tax, to the cent | High | 1. Go to the overview<br>2. Read the item total, the tax and the total | 1, 2, 3 and all 6 products | Item total = sum of the prices, tax = 8 % rounded to the cent, total = both | Pass |
| CK-006 | Cancel on the overview goes back to the products and keeps the cart | Medium | 1. Go to the overview<br>2. Click Cancel | Backpack | The products page opens and the product is still in the cart | Pass |
| CK-007 | A finished order is confirmed and empties the cart | High | 1. Go to the overview and click Finish<br>2. Click Back Home<br>3. Open the cart | Backpack | Step 1: the order is confirmed. Step 2: the product can be added again. Step 3: the cart is empty | Pass |
| CK-008 | The PDF of the order has the customer, the products and the total | Medium | 1. Finish an order of two products<br>2. Click Generate PDF order<br>3. Read the file | Backpack, Bike Light | A file swag-labs-order-&lt;date>.pdf is downloaded. It has the customer, the products and the total | Pass |
| CK-009 | An empty cart cannot be checked out | Medium | 1. Open the empty cart<br>2. Click Checkout | Empty cart | The checkout does not start | Fail ([BUG-001](../bugs/README.md)) |
| CK-010 | The item total has two decimals for every pair of products | High | 1. Add the Bike Light and the Fleece Jacket<br>2. Go to the overview | $9.99 + $49.99 | Item total: $59.98 | Fail ([BUG-002](../bugs/README.md)) |
| CK-011 | Spaces alone are not a name nor a postal code | Medium | 1. Type one space in each of the three fields<br>2. Click Continue | One space | The information is refused, as with empty fields | Fail ([BUG-003](../bugs/README.md)) |
| CK-012 | problem_user can type a last name | Medium | 1. Log in as problem_user and go to the checkout<br>2. Fill in the three fields | problem_user | Each field holds what was typed in it | Fail ([BUG-009](../bugs/README.md)) |
| CK-013 | error_user can finish an order | High | 1. Log in as error_user and go to the overview<br>2. Click Finish | error_user | The order is confirmed | Fail ([BUG-010](../bugs/README.md)) |
| CK-014 | The order is kept when the overview is refreshed | Medium | 1. Go to the overview with two products<br>2. Refresh the page<br>3. Click Finish | Backpack, Onesie | Step 2: the products and the amounts are the same. Step 3: the order is confirmed | Pass |
| CK-015 | An unusual name is accepted and printed as it was typed | Medium | 1. Place an order with an unusual name<br>2. Generate the PDF and read it | Accents, apostrophe and hyphen; 50 letters; HTML tags | The order is confirmed. The PDF has the name as it was typed | Pass |
| CK-016 | The overview does not open before the information is given | Medium | 1. Add a product<br>2. Open /checkout-step-two.html by its address | Backpack | The order cannot be finished before the name and the postal code are given | Fail ([BUG-012](../bugs/README.md)) |
| CK-017 | An order that was not placed is not confirmed | Medium | 1. Add a product<br>2. Open /checkout-complete.html by its address | Backpack | No order is confirmed | Fail ([BUG-013](../bugs/README.md)) |
| CK-018 | Back after an order does not offer to finish it again | Medium | 1. Finish an order<br>2. Press Back in the browser | Backpack | The order cannot be finished again | Fail ([BUG-014](../bugs/README.md)) |
| CK-019 | The PDF of the order prints a Vietnamese name | Medium | 1. Place an order with a Vietnamese name<br>2. Generate the PDF and read it | Nguyễn Văn Đức | The PDF has the name as it was typed | Fail ([BUG-015](../bugs/README.md)) |
