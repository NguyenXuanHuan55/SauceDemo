# Dynamic catalog

Built from the tests with [SauceDemo_TestCases.xlsx](SauceDemo_TestCases.xlsx), which has more columns.

**Before each test case:** standard_user is logged in.

| ID | Title | Priority | Steps | Test data | Expected result | Status |
|---|---|---|---|---|---|---|
| DC-001 | Spinner: every product comes after the spinner, which goes away | Medium | 1. Menu > Dynamic Catalog > Spinner<br>2. Wait for the products |  | The 6 products appear and the spinner is gone | Pass |
| DC-002 | Lazy load: scrolling to the end brings more products | Medium | 1. Menu > Dynamic Catalog > Lazy Load<br>2. Scroll to the end, twice |  | More products are added each time | Pass |
| DC-003 | Lazy load: a card loads its product when it is scrolled to | Medium | 1. Menu > Dynamic Catalog > Lazy Load<br>2. Scroll to a card | First card, sixth card | The card shows its product | Pass |
| DC-004 | Slider: the product changes by itself | Medium | 1. Menu > Dynamic Catalog > Slider<br>2. Wait |  | The next product of the catalogue is shown | Pass |
| DC-005 | Slider: each dot shows its product | Medium | 1. Menu > Dynamic Catalog > Slider<br>2. Click each dot | The 6 dots | Each dot shows its product | Pass |
