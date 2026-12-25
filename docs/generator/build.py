"""Builds the documents from the tests, test_cases.py and bugs.py:

    docs/test-cases/SauceDemo_TestCases.xlsx  and one Markdown page per feature, to read on GitHub
    docs/bugs/SauceDemo_BugList.xlsx          and README.md, to read on GitHub

    pip install -r docs/generator/requirements.txt
    python docs/generator/build.py
    python docs/generator/build.py --results allure-results [more folders]     also records the results of a run

The counts are Excel formulas, written with their value so that a viewer that does not calculate shows them too.
"""

import argparse
import datetime
import json
import re
from collections import Counter
from pathlib import Path

import xlsxwriter

from bugs import BUGS, ENVIRONMENT, FOUND_ON
from test_cases import ASSUMPTIONS, FEATURES, RULES, TEST_CASES

DOCS = Path(__file__).resolve().parent.parent
TESTS = DOCS.parent / "src" / "test" / "java" / "saucedemo"
RESULTS = Path(__file__).with_name("results.json")
SITE = "https://www.saucedemo.com"

PRIORITY = {"BLOCKER": "High", "CRITICAL": "High", "MINOR": "Low", "TRIVIAL": "Low"}
LEVELS = {"High": "#F8CBAD", "Medium": "#FFE699", "Low": "#E2EFDA"}
STATES = {"Pass": "#C6EFCE", "Fail": "#FFC7CE", "Not run": "#EDEDED"}
BUG_STATES = {"Open": "#F8CBAD", "Closed": "#C6EFCE"}
TYPES = ["Positive", "Negative", "Boundary", "Security"]
LAST = 500  # last row the formulas and the lists look at


# ---- What the tests say ----

TEST = re.compile(r'((?:    @\w+\([^\n]*\)\n)*)    @Test\(description = "([A-Z0-9]+-\d{3}) ([^"]+)"([^\n]*)\)\n    public void (\w+)')


def read_test_cases():
    """The test cases by feature, in the order of their ids."""
    features, seen = {}, set()
    for key, (sheet, path, start) in FEATURES.items():
        rows = []
        for before, case, title, _, method in TEST.findall((TESTS / path).read_text(encoding="utf8")):
            severity = re.search(r"SeverityLevel\.(\w+)", before)
            bug = re.search(r'@Issue\("([^"]+)"\)', before)
            group, steps, data, expected, kind, technique, rules, assumption = TEST_CASES[case]
            seen.add(case)
            rows.append({"id": case, "group": group, "title": title, "start": start, "steps": steps, "data": data,
                         "expected": expected, "priority": PRIORITY.get(severity.group(1) if severity else "", "Medium"),
                         "type": kind, "technique": technique, "rules": rules, "assumption": assumption,
                         "bug": bug.group(1) if bug else "", "test": f"{Path(path).stem}.{method}"})
        features[key] = (sheet, sorted(rows, key=lambda row: row["id"]))
    unknown = set(TEST_CASES) - seen
    if unknown:
        raise SystemExit(f"test_cases.py describes test cases without a test: {sorted(unknown)}")
    return features


def record_results(folders):
    """A test case passes when every one of its runs passed."""
    statuses = {}
    for folder in folders:
        for file in Path(folder).glob("*-result.json"):
            result = json.loads(file.read_text(encoding="utf8"))
            case = re.match(r"[A-Z0-9]+-\d{3}", result["name"])
            if case:
                statuses.setdefault(case.group(), []).append(result["status"])
    known = json.loads(RESULTS.read_text(encoding="utf8"))["results"] if RESULTS.exists() else {}
    for case, runs in statuses.items():
        known[case] = {"status": "Pass" if set(runs) == {"passed"} else "Fail", "runs": len(runs)}
    RESULTS.write_text(json.dumps({"date": datetime.date.today().strftime("%d/%m/%Y"), "results": dict(sorted(known.items()))},
                                  indent=1) + "\n", encoding="utf8", newline="\n")


# ---- Excel ----

class Book:
    def __init__(self, path, title):
        self.book = xlsxwriter.Workbook(str(path))
        # A fixed date: the same input gives the same file, so git shows a change only when there is one
        self.book.set_properties({"title": title, "comments": SITE, "created": datetime.datetime(2026, 12, 24)})
        base = {"font_name": "Calibri", "font_size": 11, "valign": "top", "text_wrap": True}
        make = lambda **more: self.book.add_format({**base, **more})
        self.title = make(bold=True, font_size=14, text_wrap=False)
        self.section = make(bold=True, bg_color="#DDEBF7")
        self.label = make(bold=True)
        self.text = make()
        self.left = make(align="left")
        self.percent = make(num_format="0%", align="left")
        self.head = make(bold=True, font_color="#FFFFFF", bg_color="#1F4E78", align="center", valign="vcenter", border=1,
                         border_color="#BFBFBF")
        self.cell = make(border=1, border_color="#D9D9D9")
        self.strong = make(border=1, border_color="#D9D9D9", bold=True)
        self.answer = make(border=1, border_color="#D9D9D9", bg_color="#FFF2CC")
        self.link = make(border=1, border_color="#D9D9D9", font_color="#0563C1", underline=1)
        self.colours = {colour: self.book.add_format({"bg_color": colour})
                        for colour in {*LEVELS.values(), *STATES.values(), *BUG_STATES.values()}}

    def table(self, name, columns, rows, formats=None):
        """A sheet with a header that stays, a filter and one row per record. columns: (title, width)."""
        sheet = self.book.add_worksheet(name)
        for i, (head, width) in enumerate(columns):
            sheet.set_column(i, i, width)
            sheet.write(0, i, head, self.head)
        sheet.set_row(0, 30)
        for r, row in enumerate(rows, 1):
            for c, value in enumerate(row):
                chosen = (formats or {}).get(columns[c][0], self.cell)
                if isinstance(value, tuple):  # formula and its value
                    sheet.write_formula(r, c, value[0], chosen, value[1])
                else:
                    sheet.write_string(r, c, str(value), chosen)
        sheet.freeze_panes(1, 1)
        sheet.autofilter(0, 0, max(len(rows), 1), len(columns) - 1)
        sheet.set_landscape()
        sheet.fit_to_pages(1, 0)
        sheet.repeat_rows(0)
        return sheet

    def choices(self, sheet, column, values, colours=None):
        """A list of allowed values in a column, each with its colour."""
        sheet.data_validation(1, column, LAST - 1, column, {"validate": "list", "source": list(values)})
        for value, colour in (colours or {}).items():
            sheet.conditional_format(1, column, LAST - 1, column, {"type": "cell", "criteria": "==", "value": f'"{value}"',
                                                                   "format": self.colours[colour]})


def one_page(sheet):
    sheet.set_landscape()
    sheet.fit_to_pages(1, 1)


def numbered(steps):
    return "\n".join(f"{i}. {step}" for i, step in enumerate(steps, 1))


def build_test_case_book(features, run):
    path = DOCS / "test-cases" / "SauceDemo_TestCases.xlsx"
    book = Book(path, "SauceDemo - Test cases")
    overview = book.book.add_worksheet("Overview")
    cases = [case for _, rows in features.values() for case in rows]
    status = lambda case: run["results"].get(case["id"], {}).get("status", "Not run")
    sheets = {key: f"TC - {name}" for key, (name, _) in features.items()}

    columns = [("TC ID", 11), ("Group", 16), ("Title", 36), ("Precondition", 28), ("Steps", 40), ("Test data", 32),
               ("Expected result", 46), ("Priority", 11), ("Type", 12), ("Technique", 16), ("Rule", 18), ("Assumption", 12),
               ("Related bug", 11), ("Execution", 11), ("Automated test", 44), ("Runs", 8), ("Status", 12)]
    letter = {head: chr(ord("A") + i) for i, (head, _) in enumerate(columns)}
    for key, (_, rows) in features.items():
        sheet = book.table(sheets[key], columns, [
            [c["id"], c["group"], c["title"], c["start"], numbered(c["steps"]), c["data"], c["expected"], c["priority"], c["type"],
             c["technique"], c["rules"], c["assumption"], c["bug"], "Auto", c["test"],
             run["results"].get(c["id"], {}).get("runs", 0), status(c)] for c in rows])
        for r, c in enumerate(rows, 1):
            sheet.write_number(r, 15, run["results"].get(c["id"], {}).get("runs", 0), book.cell)
        book.choices(sheet, 7, LEVELS, LEVELS)
        book.choices(sheet, 8, TYPES)
        book.choices(sheet, 13, ["Auto", "Manual"])
        book.choices(sheet, 16, STATES, STATES)

    def over_sheets(function, column, criterion=None):
        area = lambda sheet: f"'{sheet}'!${letter[column]}$2:${letter[column]}${LAST}"
        return "+".join(f"{function}({area(s)}" + (f',"{criterion}")' if criterion else ")") for s in sheets.values())

    # Rules
    rule_rows = []
    for rule, area, feature, text, source, assumption in RULES:
        covering = [c for c in cases if rule in c["rules"].split(", ")]
        bugs = ", ".join(sorted({c["bug"] for c in covering if c["bug"]}))
        rule_rows.append([rule, area, feature, text, source, "Assumed" if assumption else "Confirmed", assumption, bugs,
                          ("=" + over_sheets("COUNTIF", "Rule", f"*{rule}*"), len(covering))])
    sheet = book.table("Rules (RTM)", [("Rule ID", 11), ("Area", 18), ("Field / feature", 20), ("Rule", 60), ("Source", 28),
                                       ("Confirmed", 13), ("Assumption", 12), ("Related bug", 16), ("TCs", 8)], rule_rows)
    book.choices(sheet, 5, ["Confirmed", "Assumed"])

    # Assumptions
    sheet = book.table("Assumptions", [("ID", 9), ("Question", 46), ("Assumption used by the test cases", 46), ("Rule", 20),
                                       ("Related TCs", 26), ("Answer (fill in here)", 40), ("Status", 14)],
                       [[*row, "", "To confirm"] for row in ASSUMPTIONS], {"Answer (fill in here)": book.answer})
    book.choices(sheet, 6, ["To confirm", "Confirmed"])

    # Overview
    overview.set_column(0, 0, 34)
    overview.set_column(1, 1, 90)
    count = lambda column, value, key: ("=" + over_sheets("COUNTIF", column, value), sum(1 for c in cases if key(c) == value))
    covered = sum(1 for row in rule_rows if row[8][1] > 0)
    total = len(cases)
    lines = [
        ("title", "SauceDemo - Functional test cases"), None,
        ("Scope", "The whole shop: login, products, cart, checkout, menu and footer, dynamic catalog, and one purchase from end to end"),
        ("Environment", ENVIRONMENT + ". The smoke tests also run on Edge and Firefox"),
        ("Source of the test cases", "The behaviour of the site. It has no written requirements: what had to be assumed is in the sheet Assumptions"),
        ("Test data", "testData/jsonData: accounts.json, products.json, customer.json"),
        ("Bugs", "docs/bugs/SauceDemo_BugList.xlsx"),
        ("Last run", run["date"]), None,
        ("section", "Coverage"),
        ("Rules", (f"=COUNTA('Rules (RTM)'!$A$2:$A${LAST})", len(RULES))),
        ("Rules with at least one test case", (f"=COUNTIF('Rules (RTM)'!$I$2:$I${LAST},\">0\")", covered)),
        ("Rule coverage", ("=IF(B11=0,0,B12/B11)", covered / len(RULES)), "percent"),
        ("Assumptions to confirm", (f"=COUNTIF('Assumptions'!$G$2:$G${LAST},\"To confirm\")", len(ASSUMPTIONS))), None,
        ("section", "Test cases"),
        ("Test cases", ("=" + over_sheets("COUNTA", "TC ID"), total)),
        ("Automated", ("=" + over_sheets("COUNTIF", "Execution", "Auto"), total)),
        ("Automation rate", ("=IF(B17=0,0,B18/B17)", 1), "percent"),
        ("Runs of the last run, with the data rows", ("=" + over_sheets("SUM", "Runs"), sum(r["runs"] for r in run["results"].values()))),
        ("Related to a known bug", ("=" + over_sheets("COUNTIF", "Related bug", "BUG-*"), sum(1 for c in cases if c["bug"]))),
        *[(f"Priority {level}", count("Priority", level, lambda c: c["priority"])) for level in LEVELS],
        *[(f"Type {kind}", count("Type", kind, lambda c: c["type"])) for kind in TYPES],
        *[(f"Status {state}", count("Status", state, status)) for state in STATES], None,
        ("section", "By feature", "Total / Pass / Fail / Not run"),
    ]
    for key, (name, rows) in features.items():
        states = Counter(status(c) for c in rows)
        area = lambda column: f"'{sheets[key]}'!${letter[column]}$2:${letter[column]}${LAST}"
        lines.append((name, ("=COUNTA(" + area("TC ID") + ")" + "".join(f'&" / "&COUNTIF({area("Status")},"{s}")' for s in STATES),
                             " / ".join([str(len(rows))] + [str(states[s]) for s in STATES]))))
    lines += [None, ("section", "Legend"),
              ("Priority", "High: blocks a purchase, gives wrong data or opens the shop to the wrong person. Medium: wrong but with a way around. Low: small effect"),
              ("Type", "Positive: valid use. Negative: wrong or missing data. Boundary: a limit value. Security: access and session"),
              ("Technique", "EP: equivalence partitioning. BVA: boundary value analysis. Decision table. State transition. Error guessing. Scenario"),
              ("Status Fail", "A test case with a known bug asserts the right behaviour, so it fails until the bug is fixed. It runs in the suite knownBugs.xml"),
              ("IDs", "LG: login. IV: products. CT: cart. CK: checkout. MN: menu and footer. DC: dynamic catalog. E2E: end to end. R-: rule. A-: assumption")]
    write_overview(book, overview, lines)
    book.book.close()
    return path


def write_overview(book, sheet, lines):
    one_page(sheet)
    for r, line in enumerate(lines):
        if line is None:
            continue
        if line[0] == "title":
            sheet.write(r, 0, line[1], book.title)
        elif line[0] == "section":
            sheet.write(r, 0, line[1], book.section)
            sheet.write(r, 1, line[2] if len(line) > 2 else "", book.section)
        else:
            sheet.write(r, 0, line[0], book.label)
            chosen = book.percent if line[-1] == "percent" else book.left
            if isinstance(line[1], tuple):
                sheet.write_formula(r, 1, line[1][0], chosen, line[1][1])
            else:
                sheet.write_string(r, 1, line[1], book.text)


def has_picture(bug):
    return (DOCS / "bugs" / "images" / f"{bug}.png").exists()


def build_bug_book():
    path = DOCS / "bugs" / "SauceDemo_BugList.xlsx"
    book = Book(path, "SauceDemo - Bug list")
    statistics = book.book.add_worksheet("Statistics")
    overview = book.book.add_worksheet("Overview")
    columns = [("Bug ID", 11), ("Severity", 11), ("Type", 14), ("User", 18), ("Screen", 26), ("Title", 38), ("Steps to reproduce", 52),
               ("Expected result", 38), ("Actual result", 42), ("Status", 11), ("Note", 40), ("Test case", 11), ("Found on", 12),
               ("Fixed on", 12), ("Found by", 22), ("Picture", 14)]
    rows = [[bug, severity, kind, user, screen, title, numbered(steps), expected, actual, state, note, case, FOUND_ON, fixed,
             "Exploratory, then automated", ""]
            for bug, severity, kind, user, screen, title, steps, expected, actual, note, case, state, fixed in BUGS]
    sheet = book.table("Bug list", columns, rows, {"Title": book.strong})
    for r, row in enumerate(rows, 1):
        if has_picture(row[0]):
            sheet.write_url(r, 15, f"external:images/{row[0]}.png", book.link, "Open picture")
    book.choices(sheet, 1, LEVELS, LEVELS)
    book.choices(sheet, 9, BUG_STATES, BUG_STATES)

    area = lambda column: f"'Bug list'!${column}$2:${column}${LAST}"
    count = lambda pairs: ("=COUNTIFS(" + ",".join(f'{area(c)},"{v}"' for c, v in pairs) + ")",
                           sum(1 for row in rows if all(row[ord(c) - ord("A")] == v for c, v in pairs)))

    # Statistics
    statistics.hide_gridlines(2)
    one_page(statistics)
    statistics.set_column(0, 0, 30)
    statistics.set_column(1, 4, 12)
    statistics.write(0, 0, "SauceDemo - Bug statistics", book.title)
    statistics.write(1, 0, f"Counted from the sheet Bug list. Bugs found on {FOUND_ON}", book.book.add_format({"font_color": "#595959"}))
    line = 3
    first = {}
    for heading, column, values in (("Severity", "B", list(LEVELS)), ("User", "D", sorted({r[3] for r in rows})),
                                    ("Screen", "E", sorted({r[4] for r in rows})), ("Type", "C", sorted({r[2] for r in rows}))):
        for c, head in enumerate((f"By {heading.lower()}", "Found", "Open", "Closed")):
            statistics.write(line, c, head, book.head)
        first[heading] = line + 1
        for value in values:
            line += 1
            statistics.write(line, 0, value, book.cell)
            for c, extra in enumerate(([], [("J", "Open")], [("J", "Closed")]), 1):
                formula, number = count([(column, value), *extra])
                statistics.write_formula(line, c, formula, book.cell, number)
        line += 1
        statistics.write(line, 0, "Total", book.strong)
        for c in range(1, 4):
            letter = "ABCD"[c]
            number = [len(rows), sum(r[9] == "Open" for r in rows), sum(r[9] == "Closed" for r in rows)][c - 1]
            statistics.write_formula(line, c, f"=SUM({letter}{first[heading] + 1}:{letter}{line})", book.strong, number)
        first[heading] = (first[heading], line - 1)
        line += 2
    for heading, row in (("Severity", 3), ("Screen", 19)):
        chart = book.book.add_chart({"type": "bar"})
        top, bottom = first[heading]
        points = [{"fill": {"color": colour}} for colour in ("#C55A11", "#E0A800", "#70AD47")] if heading == "Severity" else None
        chart.add_series({"name": "Bugs", "categories": ["Statistics", top, 0, bottom, 0], "values": ["Statistics", top, 1, bottom, 1],
                          "data_labels": {"value": True}, "fill": {"color": "#1F4E78"}, "gap": 60, **({"points": points} if points else {})})
        chart.set_title({"name": f"Bugs by {heading.lower()}", "name_font": {"size": 12}, "overlay": False})
        chart.set_legend({"none": True})
        chart.set_x_axis({"visible": False, "major_gridlines": {"visible": False}, "min": 0})
        chart.set_y_axis({"reverse": True, "line": {"none": True}, "major_tick_mark": "none"})
        chart.set_size({"width": 560, "height": 290})
        statistics.insert_chart(row, 5, chart)

    # Overview
    overview.set_column(0, 0, 28)
    overview.set_column(1, 1, 80)
    total = (f"=COUNTA({area('A')})", len(rows))
    write_overview(book, overview, [
        ("title", "SauceDemo - Bug list"), None,
        ("Site", SITE), ("Environment", ENVIRONMENT), ("Found on", FOUND_ON),
        ("Source", "Exploring the site while writing the test cases. Each bug then got an automated test"),
        ("On purpose", "Sauce Demo is made for practice. BUG-006 to BUG-010 and BUG-016 to BUG-019 are put there for the special users. "
                       "BUG-001 to BUG-005 and BUG-011 to BUG-015 happen with every user and are not announced by the site"), None,
        ("section", "Bugs"), ("Total", total),
        *[(f"Severity {level}", count([("B", level)])) for level in LEVELS],
        *[(f"Status {state}", count([("J", state)])) for state in BUG_STATES], None,
        ("section", "Severity"),
        ("High", "Blocks a purchase, shows a wrong amount or exposes the data of another user"),
        ("Medium", "Wrong, with a way around"),
        ("Low", "Display only, no effect on the order"), None,
        ("section", "Status"),
        ("Open", "The test of the bug asserts the right behaviour and fails (suite knownBugs.xml)"),
        ("Closed", "The test passes and has joined the regression suite")])
    book.book.close()
    return path


# ---- Markdown, for GitHub ----

def markdown_table(head, rows):
    return ["| " + " | ".join(head) + " |", "|" + "---|" * len(head), *("| " + " | ".join(row) + " |" for row in rows)]


def write(path, lines):
    path.write_text("\n".join(lines) + "\n", encoding="utf8", newline="\n")


def build_markdown(features, run):
    for key, (name, rows) in features.items():
        write(DOCS / "test-cases" / f"{key}.md", [
            f"# {name}", "", "Built from the tests with [SauceDemo_TestCases.xlsx](SauceDemo_TestCases.xlsx), which has more columns.", "",
            f"**Before each test case:** {rows[0]['start']}.", "",
            *markdown_table(["ID", "Title", "Priority", "Steps", "Test data", "Expected result", "Status"], [
                [c["id"], c["title"], c["priority"], "<br>".join(numbered(c["steps"]).split("\n")), c["data"], c["expected"].replace("<", "&lt;"),
                 run["results"].get(c["id"], {}).get("status", "Not run") + (f" ([{c['bug']}](../bugs/README.md))" if c["bug"] else "")]
                for c in rows])])

    anchor = lambda bug, title: re.sub(r"[^\w\- ]", "", f"{bug} {title}".lower()).replace(" ", "-")
    lines = ["# Bugs found", "",
             f"Seen on {ENVIRONMENT}, on {FOUND_ON}. The same list is in [SauceDemo_BugList.xlsx](SauceDemo_BugList.xlsx).", "",
             "Each bug has a test that asserts the right behaviour, in the group `knownBug`: it fails until the bug is fixed, then it joins the "
             "regression suite.", "",
             "```", "./mvnw clean test -Dsuite=src/test/resources/suites/knownBugs.xml", "```", "",
             *markdown_table(["Bug", "Title", "User", "Severity", "Status", "Test case"],
                             [[f"[{b[0]}](#{anchor(b[0], b[5])})", b[5], b[3], b[1], b[11], b[10]] for b in BUGS]), "",
             "Sauce Demo is made for practice. BUG-006 to BUG-010 and BUG-016 to BUG-019 are put there on purpose for the special users. "
             "BUG-001 to BUG-005 and BUG-011 to BUG-015 happen with every user, `standard_user` included, and are not announced by the site.", ""]
    for bug, severity, kind, user, screen, title, steps, expected, actual, note, case, state, fixed in BUGS:
        lines += [f"## {bug} {title}", "", f"{severity}, {screen}", "", "**Steps**", "", *numbered(steps).split("\n"), "",
                  f"**Expected:** {expected}", "", f"**Actual:** {actual}", "", *([note, ""] if note else []),
                  *([f"![{bug}](images/{bug}.png)", ""] if has_picture(bug) else [])]
    write(DOCS / "bugs" / "README.md", lines[:-1])


def main():
    parser = argparse.ArgumentParser(description="Builds the workbooks and the Markdown pages of docs")
    parser.add_argument("--results", nargs="+", metavar="FOLDER", help="Allure results to record first")
    options = parser.parse_args()
    if options.results:
        record_results(options.results)
    run = json.loads(RESULTS.read_text(encoding="utf8")) if RESULTS.exists() else {"date": "-", "results": {}}
    features = read_test_cases()
    print(build_test_case_book(features, run))
    print(build_bug_book())
    build_markdown(features, run)


if __name__ == "__main__":
    main()
