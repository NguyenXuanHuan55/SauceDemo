# Menu and footer

Built from the tests with [SauceDemo_TestCases.xlsx](SauceDemo_TestCases.xlsx), which has more columns.

**Before each test case:** standard_user is logged in, on the products page.

| ID | Title | Priority | Steps | Test data | Expected result | Status |
|---|---|---|---|---|---|---|
| MN-001 | The menu opens and closes | Medium | 1. Open the menu<br>2. Close the menu |  | The menu appears, then goes away | Pass |
| MN-002 | All Items goes back to the products from the cart | Medium | 1. Open the cart<br>2. Menu > All Items |  | The products page opens with its 6 products | Pass |
| MN-003 | About leads to the site of Sauce Labs | Low | 1. Read the address of the link About |  | The link leads to https://saucelabs.com/ | Pass |
| MN-004 | Reset App State empties the cart | Medium | 1. Add a product<br>2. Menu > Reset App State | Backpack | The cart is empty and shows no number | Pass |
| MN-005 | The footer leads to the social networks of Sauce Labs | Low | 1. Read the addresses of the social links | X, Facebook, LinkedIn | Each link leads to the page of Sauce Labs | Pass |
| MN-006 | The footer shows the current year | Low | 1. Read the copyright |  | It has the current year | Pass |
| MN-007 | After Reset App State the products can be added again | Medium | 1. Add a product<br>2. Menu > Reset App State<br>3. Look at the button of the product | Backpack | The button is Add to cart again | Fail ([BUG-004](../bugs/README.md)) |
