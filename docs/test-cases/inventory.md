# Products

Built from the tests with [SauceDemo_TestCases.xlsx](SauceDemo_TestCases.xlsx), which has more columns.

**Before each test case:** standard_user is logged in, on the products page.

| ID | Title | Priority | Steps | Test data | Expected result | Status |
|---|---|---|---|---|---|---|
| IV-001 | Every product shows its name, description and price | High | 1. Read the products of the page | products.json | The 6 products of the catalogue are shown, each with its name, description and price | Pass |
| IV-002 | The products are sorted by name from A to Z at first | Medium | 1. Read the sort box and the products |  | "Name (A to Z)" is active, the 4 sort options are offered, the products are in that order | Pass |
| IV-003 | The products are sorted by name in both directions | Medium | 1. Sort by Name (Z to A)<br>2. Sort by Name (A to Z) |  | The products follow each choice | Pass |
| IV-004 | The products are sorted by price in both directions | Medium | 1. Sort by price | Low to high; high to low | The prices are in order and no product is lost | Pass |
| IV-005 | Every product has its own picture and the picture loads | Medium | 1. Wait for the pictures |  | Every picture loads and the 6 pictures are different | Pass |
| IV-006 | The name of a product opens its page with the same details | High | 1. Click the name of a product | Each of the 6 products | The page of the product shows the same name, description and price | Pass |
| IV-007 | The picture of a product opens its page, Back to products returns to the list | Medium | 1. Click the picture of a product<br>2. Click Back to products | Sauce Labs Onesie | Step 1: the page of the product opens. Step 2: the list is shown again | Pass |
| IV-008 | The address of a product that does not exist says so | Low | 1. Open /inventory-item.html?id=999 | id = 999 | The page says "ITEM NOT FOUND" | Pass |
| IV-009 | problem_user can sort the products | Medium | 1. Log in as problem_user<br>2. Sort by Name (Z to A) | problem_user | The products are sorted from Z to A | Fail ([BUG-006](../bugs/README.md)) |
| IV-010 | visual_user sees the real prices | Medium | 1. Log in as visual_user<br>2. Compare the prices with the catalogue | visual_user, products.json | The prices are those of the catalogue | Fail ([BUG-007](../bugs/README.md)) |
| IV-011 | problem_user sees the picture of each product | Medium | 1. Log in as problem_user<br>2. Look at the pictures | problem_user | The 6 pictures are different | Fail ([BUG-008](../bugs/README.md)) |
| IV-012 | The chosen order is kept after looking at a product | Low | 1. Sort by Price (high to low)<br>2. Open a product<br>3. Click Back to products | Fleece Jacket | The products are still sorted by price, from high to low | Fail ([BUG-011](../bugs/README.md)) |
| IV-013 | error_user can sort the products | Medium | 1. Log in as error_user<br>2. Sort by Name (Z to A) | error_user | The products are sorted from Z to A, without an error message | Fail ([BUG-016](../bugs/README.md)) |
| IV-014 | The products page opens within 3 seconds for performance_glitch_user | Medium | 1. Log in as performance_glitch_user and open a product<br>2. Click Back to products and measure the time | performance_glitch_user, limit 3 seconds | The products page opens within 3 seconds | Fail ([BUG-019](../bugs/README.md)) |
