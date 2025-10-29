package com.javamastery.currency.helper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class LoggingHelper {

  public static String getCurrentMethod() {
    StackTraceElement element = Thread.currentThread().getStackTrace()[2];
    return element.getMethodName();
  }
}
