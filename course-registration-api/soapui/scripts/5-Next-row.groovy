// Step "Next row" (Groovy Script): loop back to "Load row" until every CSV row has run
def tc = testRunner.testCase
int i = (tc.getPropertyValue("rowIndex") ?: "0") as int
int count = tc.getPropertyValue("rowCount") as int

if (i + 1 < count) {
    tc.setPropertyValue("rowIndex", String.valueOf(i + 1))
    testRunner.gotoStepByName("Load row")
} else {
    log.info "All ${count} rows done"
}
