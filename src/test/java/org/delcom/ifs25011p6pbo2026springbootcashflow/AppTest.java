package org.delcom.ifs25011p6pbo2026springbootcashflow;

import com.vaadin.flow.server.AppShellSettings;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AppTest {

    @Test
    void appIsSpringBootApplication() {
        assertThat(App.class.isAnnotationPresent(SpringBootApplication.class)).isTrue();
    }

    @Test
    void configurePageSetsCashflowTitle() {
        AppShellSettings settings = mock(AppShellSettings.class);
        new App().configurePage(settings);
        verify(settings).setPageTitle("Cashflow");
    }

    @Test
    void mainLoadsDotEnvAndRunsSpringApplication() {
        String[] args = {"--test"};
        try (MockedStatic<SpringApplication> mocked = Mockito.mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(App.class, args))
                    .thenReturn(mock(ConfigurableApplicationContext.class));
            App.main(args);
            mocked.verify(() -> SpringApplication.run(App.class, args));
        }
    }
}
