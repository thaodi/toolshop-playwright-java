package com.toolshop.core;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Tracing;
import com.toolshop.tests.base.BaseUITest;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.nio.file.Path;
import java.nio.file.Paths;

public class FailureEvidence implements AfterTestExecutionCallback {

    @Override
    public void afterTestExecution(ExtensionContext ctx){
        BaseUITest test = (BaseUITest) ctx.getRequiredTestInstance();
        boolean failed = ctx.getExecutionException().isPresent();

        if(!failed){
            test.context().tracing().stop();
            return;
        }

        Path dir = Paths.get("target", "evidence", ctx.getRequiredTestMethod().getName());
        test.page().screenshot(new Page.ScreenshotOptions().setPath(dir.resolve("failure.png")).setFullPage(true));
        test.context().tracing().stop(new Tracing.StopOptions().setPath(dir.resolve("trace.zip")));
        System.out.println("Evidence: " + dir.toAbsolutePath());
    }
}
