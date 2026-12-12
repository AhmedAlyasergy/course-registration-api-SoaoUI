// Script Assertion on step "Register row": compare the response with the CSV row
import groovy.json.JsonSlurper

def tc = messageExchange.modelItem.testStep.testCase
def rowId          = tc.getPropertyValue("id")
def expectedStatus = tc.getPropertyValue("expectedStatus") as int
def expectedResult = tc.getPropertyValue("expectedResult")

def actualStatus = messageExchange.response.statusCode
def json = new JsonSlurper().parseText(messageExchange.responseContent)
// Approved responses have "status":"APPROVED"; rejected ones have "error":"<CODE>"
def actualResult = (json.status instanceof String) ? json.status : json.error

assert actualStatus == expectedStatus && actualResult == expectedResult :
    "${rowId} (${tc.getPropertyValue('technique')}): expected ${expectedStatus} ${expectedResult} " +
    "but got ${actualStatus} ${actualResult}"
