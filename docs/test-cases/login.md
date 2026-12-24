# Login

Built from the tests with [SauceDemo_TestCases.xlsx](SauceDemo_TestCases.xlsx), which has more columns.

**Before each test case:** The login page is open, with no session and an empty cart.

| ID | Title | Priority | Steps | Test data | Expected result | Status |
|---|---|---|---|---|---|---|
| LG-001 | An accepted account logs in and sees the products | High | 1. Type the username and the password<br>2. Click Login | standard_user, problem_user, performance_glitch_user, error_user, visual_user | The products page /inventory.html opens | Pass |
| LG-002 | A locked out account is refused with the reason | High | 1. Log in as locked_out_user | locked_out_user | The message "Epic sadface: Sorry, this user has been locked out." is shown and the login form stays | Pass |
| LG-003 | A wrong account is refused, without saying which part is wrong | High | 1. Log in with a wrong account | Wrong password; unknown username; username in capitals; password in capitals; space after the username; SQL injection | The message "Epic sadface: Username and password do not match any user in this service" is shown and the login form stays | Pass |
| LG-004 | The username and the password are required | Medium | 1. Leave one field or both empty<br>2. Click Login | Both empty; no username; no password | The message names the first missing field: "Username is required" or "Password is required" | Pass |
| LG-005 | The error message and the marks of the fields go away when it is closed | Low | 1. Click Login with both fields empty<br>2. Click the cross of the message |  | Step 1: both fields are marked wrong. Step 2: the message and the marks are gone | Pass |
| LG-006 | The password is not readable while it is typed | Medium | 1. Type a text in the password field | any text | The text is hidden (field of type password) | Pass |
| LG-007 | A page opened by its address without a login asks to log in | High | 1. Without logging in, open the address of a page of the shop | Products; product details; cart; the three checkout pages | The login page opens and says "You can only access '&lt;page>' when you are logged in." | Pass |
| LG-008 | After the logout the shop is closed, also with the Back button | High | 1. Log in<br>2. Menu > Logout<br>3. Press Back in the browser | standard_user | Step 2: the login page opens. Step 3: the products are not shown and the shop asks to log in | Pass |
| LG-009 | The login is kept when the page is refreshed | Medium | 1. Log in<br>2. Refresh the page | standard_user | The products page is still shown | Pass |
| LG-010 | A session that has ended asks to log in again | Medium | 1. Log in<br>2. Delete the session cookie<br>3. Refresh the page | standard_user | The shop asks to log in | Pass |
| LG-011 | The Enter key logs in like the button | Medium | 1. Type the username and the password<br>2. Press Enter in the password field | standard_user | The products page /inventory.html opens | Pass |
