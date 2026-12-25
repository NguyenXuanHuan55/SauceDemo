# Bugs found

Seen on https://www.saucedemo.com, Chrome 159, Windows 11, on 24/12/2026. The same list is in [SauceDemo_BugList.xlsx](SauceDemo_BugList.xlsx).

Each bug has a test that asserts the right behaviour, in the group `knownBug`: it fails until the bug is fixed, then it joins the regression suite.

```
./mvnw clean test -Dsuite=src/test/resources/suites/knownBugs.xml
```

| Bug | Title | User | Severity | Status | Test case |
|---|---|---|---|---|---|
| [BUG-001](#bug-001-an-empty-cart-can-be-checked-out) | An empty cart can be checked out | Every user | Medium | Open | CK-009 |
| [BUG-002](#bug-002-the-item-total-shows-a-rounding-error) | The item total shows a rounding error | Every user | High | Open | CK-010 |
| [BUG-003](#bug-003-spaces-alone-are-accepted-as-name-and-postal-code) | Spaces alone are accepted as name and postal code | Every user | Medium | Open | CK-011 |
| [BUG-004](#bug-004-after-reset-app-state-the-button-still-says-remove) | After Reset App State the button still says Remove | Every user | Low | Open | MN-007 |
| [BUG-005](#bug-005-the-next-user-gets-the-cart-of-the-previous-one) | The next user gets the cart of the previous one | Every user | High | Open | CT-009 |
| [BUG-006](#bug-006-problem_user-cannot-sort-the-products) | problem_user cannot sort the products | problem_user | Medium | Open | IV-009 |
| [BUG-007](#bug-007-visual_user-sees-wrong-prices) | visual_user sees wrong prices | visual_user | High | Open | IV-010 |
| [BUG-008](#bug-008-problem_user-sees-the-same-picture-for-every-product) | problem_user sees the same picture for every product | problem_user | Medium | Open | IV-011 |
| [BUG-009](#bug-009-problem_user-cannot-type-a-last-name) | problem_user cannot type a last name | problem_user | High | Open | CK-012 |
| [BUG-010](#bug-010-error_user-cannot-finish-an-order) | error_user cannot finish an order | error_user | High | Open | CK-013 |
| [BUG-011](#bug-011-the-chosen-order-is-lost-after-looking-at-a-product) | The chosen order is lost after looking at a product | Every user | Low | Open | IV-012 |
| [BUG-012](#bug-012-the-overview-opens-without-the-information-of-the-customer) | The overview opens without the information of the customer | Every user | Medium | Open | CK-016 |
| [BUG-013](#bug-013-an-order-that-was-not-placed-is-confirmed) | An order that was not placed is confirmed | Every user | Medium | Open | CK-017 |
| [BUG-014](#bug-014-back-after-an-order-lets-the-user-finish-it-again) | Back after an order lets the user finish it again | Every user | Medium | Open | CK-018 |
| [BUG-015](#bug-015-the-pdf-garbles-a-vietnamese-name) | The PDF garbles a Vietnamese name | Every user | Medium | Open | CK-019 |
| [BUG-016](#bug-016-error_user-cannot-sort-the-products) | error_user cannot sort the products | error_user | Medium | Open | IV-013 |
| [BUG-017](#bug-017-error_user-cannot-add-three-of-the-products) | error_user cannot add three of the products | error_user | High | Open | CT-011 |
| [BUG-018](#bug-018-error_user-cannot-remove-a-product-from-the-products-page) | error_user cannot remove a product from the products page | error_user | Medium | Open | CT-012 |
| [BUG-019](#bug-019-the-products-page-takes-5-seconds-for-performance_glitch_user) | The products page takes 5 seconds for performance_glitch_user | performance_glitch_user | Medium | Open | IV-014 |

Sauce Demo is made for practice. BUG-006 to BUG-010 and BUG-016 to BUG-019 are put there on purpose for the special users. BUG-001 to BUG-005 and BUG-011 to BUG-015 happen with every user, `standard_user` included, and are not announced by the site.

## BUG-001 An empty cart can be checked out

Medium, Cart

**Steps**

1. Log in as standard_user, with an empty cart.
2. Open the cart and click Checkout.

**Expected:** The checkout does not start: an order needs at least one product.

**Actual:** The page "Checkout: Your Information" opens.

![BUG-001](images/BUG-001.png)

## BUG-002 The item total shows a rounding error

High, Checkout: Overview

**Steps**

1. Log in as standard_user.
2. Add the Sauce Labs Bike Light ($9.99) and the Sauce Labs Fleece Jacket ($49.99).
3. Go through the checkout to the overview.

**Expected:** Item total: $59.98

**Actual:** Item total: $59.980000000000004

The prices are added as floating point numbers and the sum is shown without rounding, while the tax and the total are rounded. The Onesie with the Fleece Jacket gives $57.980000000000004.

![BUG-002](images/BUG-002.png)

## BUG-003 Spaces alone are accepted as name and postal code

Medium, Checkout: Your Information

**Steps**

1. Log in as standard_user, add a product, go to "Checkout: Your Information".
2. Type one space in First Name, Last Name and Zip/Postal Code.
3. Click Continue.

**Expected:** "Error: First Name is required", as with an empty field.

**Actual:** The overview opens and the order can be sent to nobody.

![BUG-003](images/BUG-003.png)

## BUG-004 After Reset App State the button still says Remove

Low, Products

**Steps**

1. Log in as standard_user and add the Sauce Labs Backpack.
2. Menu > Reset App State, then close the menu.

**Expected:** The cart is empty and the button of the Backpack is "Add to cart" again.

**Actual:** The cart is empty but the button still says "Remove".

The button is right again once the page is opened again.

![BUG-004](images/BUG-004.png)

## BUG-005 The next user gets the cart of the previous one

High, Cart

**Steps**

1. Log in as standard_user, add the Sauce Labs Backpack, log out.
2. In the same browser log in as performance_glitch_user and open the cart.

**Expected:** The cart is empty.

**Actual:** The cart holds the Backpack of the first user.

The cart is kept in the browser (local storage, cart-contents) under one key for all users.

![BUG-005](images/BUG-005.png)

## BUG-006 problem_user cannot sort the products

Medium, Products

**Steps**

1. Log in as problem_user.
2. Sort the products by "Name (Z to A)".

**Expected:** The products are sorted from Z to A.

**Actual:** Nothing changes and the box goes back to "Name (A to Z)".

Put there on purpose by the site.

![BUG-006](images/BUG-006.png)

## BUG-007 visual_user sees wrong prices

High, Products

**Steps**

1. Log in as visual_user.
2. Compare the prices with the catalogue.

**Expected:** The prices of the catalogue, for example $29.99 for the Backpack.

**Actual:** Each price is random and changes every time the page is opened.

Put there on purpose by the site.

![BUG-007](images/BUG-007.png)

## BUG-008 problem_user sees the same picture for every product

Medium, Products

**Steps**

1. Log in as problem_user.
2. Look at the pictures of the products.

**Expected:** Each product has its own picture.

**Actual:** The six products show the same picture of a dog.

Put there on purpose by the site.

![BUG-008](images/BUG-008.png)

## BUG-009 problem_user cannot type a last name

High, Checkout: Your Information

**Steps**

1. Log in as problem_user, add the Backpack, go to "Checkout: Your Information".
2. Type "Anna" in First Name, then "Tester" in Last Name.

**Expected:** First Name "Anna", Last Name "Tester".

**Actual:** Each letter typed in Last Name replaces First Name, which ends as "r". Last Name stays empty and the order cannot go on.

Put there on purpose by the site.

![BUG-009](images/BUG-009.png)

## BUG-010 error_user cannot finish an order

High, Checkout: Overview

**Steps**

1. Log in as error_user, add the Backpack, go to the overview.
2. Click Finish.

**Expected:** The order is confirmed.

**Actual:** Nothing happens: the page stays on the overview without a message.

Put there on purpose by the site.

![BUG-010](images/BUG-010.png)

## BUG-011 The chosen order is lost after looking at a product

Low, Products

**Steps**

1. Log in as standard_user.
2. Sort the products by "Price (high to low)".
3. Open a product and click Back to products.

**Expected:** The products are still sorted by price, from high to low.

**Actual:** The products are sorted by "Name (A to Z)" again.

![BUG-011](images/BUG-011.png)

## BUG-012 The overview opens without the information of the customer

Medium, Checkout: Overview

**Steps**

1. Log in as standard_user and add a product.
2. Open https://www.saucedemo.com/checkout-step-two.html.

**Expected:** The shop asks for the name and the postal code first.

**Actual:** The overview opens and Finish places an order sent to nobody.

![BUG-012](images/BUG-012.png)

## BUG-013 An order that was not placed is confirmed

Medium, Checkout: Complete!

**Steps**

1. Log in as standard_user and add a product.
2. Open https://www.saucedemo.com/checkout-complete.html.

**Expected:** No order is confirmed.

**Actual:** The page says "Thank you for your order!" while the product is still in the cart.

![BUG-013](images/BUG-013.png)

## BUG-014 Back after an order lets the user finish it again

Medium, Checkout: Overview

**Steps**

1. Log in as standard_user and place an order.
2. Press Back in the browser.
3. Click Finish.

**Expected:** The order cannot be finished again.

**Actual:** The overview opens without a product, with a total of $0.00. Finish confirms a second, empty order.

Like BUG-001, the shop accepts an order without a product.

![BUG-014](images/BUG-014.png)

## BUG-015 The PDF garbles a Vietnamese name

Medium, PDF of the order

**Steps**

1. Log in as standard_user and place an order with First Name "Nguyễn Văn" and Last Name "Đức".
2. Click Generate PDF order.
3. Open the file.

**Expected:** SHIP TO has "Nguyễn Văn Đức".

**Actual:** SHIP TO has other letters and gaps in place of ễ, ă and Đ.

Western European letters are printed right (José Müller-O'Neil).

![BUG-015](images/BUG-015.png)

## BUG-016 error_user cannot sort the products

Medium, Products

**Steps**

1. Log in as error_user.
2. Sort the products by "Name (Z to A)".

**Expected:** The products are sorted from Z to A.

**Actual:** The browser shows "Sorting is broken! This error has been reported to Backtrace." and the order does not change.

Put there on purpose by the site.

![BUG-016](images/BUG-016.png)

## BUG-017 error_user cannot add three of the products

High, Products

**Steps**

1. Log in as error_user.
2. Click Add to cart on each of the 6 products.

**Expected:** The 6 products are in the cart.

**Actual:** Nothing happens for the Bolt T-Shirt, the Fleece Jacket and the red T-Shirt: the cart shows 3.

Put there on purpose by the site.

![BUG-017](images/BUG-017.png)

## BUG-018 error_user cannot remove a product from the products page

Medium, Products

**Steps**

1. Log in as error_user and add the Backpack.
2. Click Remove on the products page.

**Expected:** The cart is empty and the button is Add to cart again.

**Actual:** Nothing happens: the product stays in the cart.

Put there on purpose by the site. Remove works on the page of the cart.

![BUG-018](images/BUG-018.png)

## BUG-019 The products page takes 5 seconds for performance_glitch_user

Medium, Products

**Steps**

1. Log in as performance_glitch_user and open a product.
2. Click Back to products.

**Expected:** The products page opens within 3 seconds.

**Actual:** It opens after about 5 seconds, against 0.3 second for standard_user.

Put there on purpose by the site. No picture: the page looks right once it is open.
