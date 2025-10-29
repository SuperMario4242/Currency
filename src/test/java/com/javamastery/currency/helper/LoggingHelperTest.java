package com.javamastery.currency.helper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class LoggingHelperTest {

  @Test
  void getCurrentMethod_shouldReturnCallingMethodName() {
    String methodName = callHelperMethod();

    assertEquals("callHelperMethod", methodName);
  }

  private String callHelperMethod() {

    return LoggingHelper.getCurrentMethod();
  }
}
