# Cart

Built from the tests with [SauceDemo_TestCases.xlsx](SauceDemo_TestCases.xlsx), which has more columns.

**Before each test case:** standard_user is logged in, on the products page, with an empty cart.

| ID | Title | Priority | Steps | Test data | Expected result | Status |
|---|---|---|---|---|---|---|
| CT-001 | A product added to the cart is counted and its button becomes Remove | High | 1. Add the Backpack | Sauce Labs Backpack | The cart goes from no number to 1. The button of the Backpack is Remove, the other buttons stay Add to cart | Pass |
| CT-002 | The cart lists every product added, in the order it was added, one of each | High | 1. Add the 6 products<br>2. Open the cart | All 6 products | The cart shows 6 and lists the 6 products in the order they were added, quantity 1 each | Pass |
| CT-003 | A product is removed from the products page | Medium | 1. Add two products<br>2. Click Remove on one of them<br>3. Open the cart | Backpack, Onesie | Step 2: the number is 1 and the button is Add to cart again. Step 3: only the other product is listed | Pass |
| CT-004 | A product is removed from the cart page and does not come back | High | 1. Add two products and open the cart<br>2. Remove one of them<br>3. Refresh the page | Backpack, Onesie | Only the other product is listed, also after the refresh | Pass |
| CT-005 | The number disappears when the last product is removed | Medium | 1. Add one product and open the cart<br>2. Remove it | Bike Light | The cart is empty and shows no number | Pass |
| CT-006 | A product is added and removed from its own page | Medium | 1. Open the page of a product<br>2. Add it<br>3. Remove it | Fleece Jacket | Step 2: the number is 1. Step 3: the number is gone | Pass |
| CT-007 | Continue Shopping goes back to the products and keeps the cart | Medium | 1. Add a product and open the cart<br>2. Click Continue Shopping | Backpack | The products page opens and the product is still in the cart | Pass |
| CT-008 | The same user finds the cart again after logging out and in | Medium | 1. Add a product<br>2. Log out<br>3. Log in as the same user<br>4. Open the cart | standard_user, Backpack | The product is still in the cart | Pass |
| CT-009 | The next user of the browser does not get the cart of the previous one | High | 1. Add a product<br>2. Log out<br>3. Log in as another user<br>4. Open the cart | standard_user, then performance_glitch_user | The cart of the second user is empty | Fail ([BUG-005](../bugs/README.md)) |
| CT-010 | An empty cart opens without a product | Medium | 1. Open the cart without adding a product<br>2. Click Continue Shopping | Empty cart | Step 1: the cart has no product and no number. Step 2: the 6 products are shown | Pass |
| CT-011 | error_user can add every product | High | 1. Log in as error_user<br>2. Add the 6 products | error_user, all 6 products | The cart shows 6 and every button is Remove | Fail ([BUG-017](../bugs/README.md)) |
| CT-012 | error_user can remove a product from the products page | Medium | 1. Log in as error_user and add a product<br>2. Click Remove on the products page | error_user, Backpack | The button is Add to cart again and the cart has no number | Fail ([BUG-018](../bugs/README.md)) |
