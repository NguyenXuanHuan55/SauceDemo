# End to end

Built from the tests with [SauceDemo_TestCases.xlsx](SauceDemo_TestCases.xlsx), which has more columns.

**Before each test case:** The login page is open, with no session and an empty cart.

| ID | Title | Priority | Steps | Test data | Expected result | Status |
|---|---|---|---|---|---|---|
| E2E-001 | A customer logs in, buys products and logs out | High | 1. Log in<br>2. Sort by price and add the products<br>3. Open the cart<br>4. Fill in the information<br>5. Check the overview and finish<br>6. Log out | standard_user with 3 products; performance_glitch_user with 1 product | The cart, the overview and the total are right, the order is confirmed, the cart is empty, the login page is back | Pass |
| E2E-002 | A customer buys products on a phone, without scrolling sideways | Medium | 1. Use a screen of 390 x 844<br>2. Log in and add two products<br>3. Go through the checkout and finish<br>4. Log out | standard_user, Backpack, Bike Light | The order is confirmed with the right total. No page has to be scrolled sideways | Pass |
