// Step "Load row" (Groovy Script): copy one CSV row into TestCase properties
def tc = testRunner.testCase
def dir = new File(context.expand('${projectDir}'))
def lines = new File(dir, "test-data/gpa-credit-limit.csv").readLines().findAll { it.trim() }
def header = lines[0].split(",")*.trim()
int i = (tc.getPropertyValue("rowIndex") ?: "0") as int
def values = lines[i + 1].split(",")*.trim()

header.eachWithIndex { name, k -> tc.setPropertyValue(name, values[k]) }
tc.setPropertyValue("rowCount", String.valueOf(lines.size() - 1))

log.info "Row ${i + 1}: " + header.collect { it + "=" + tc.getPropertyValue(it) }.join(", ")
