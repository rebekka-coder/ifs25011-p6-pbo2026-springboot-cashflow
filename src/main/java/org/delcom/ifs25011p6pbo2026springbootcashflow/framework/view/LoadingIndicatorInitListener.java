package org.delcom.ifs25011p6pbo2026springbootcashflow.framework.view;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Konfigurasi global indikator loading/koneksi Vaadin, termasuk landmark aksesibilitas. */
@Component
public class LoadingIndicatorInitListener implements VaadinServiceInitListener {

    /** Menjadikan indikator koneksi bawaan Vaadin sebuah landmark "region" agar lolos Axe. */
    private static final String LANDMARK_JS = """
            const mark = () => document.querySelectorAll('vaadin-connection-indicator').forEach(e => {
                e.setAttribute('role', 'region');
                e.setAttribute('aria-label', 'Status koneksi');
            });
            mark();
            new MutationObserver(mark).observe(document.body, { childList: true });
            """;

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(uiEvent -> {
            var ui = uiEvent.getUI();
            var config = ui.getLoadingIndicatorConfiguration();
            config.setFirstDelay(150);
            config.setSecondDelay(600);
            config.setThirdDelay(1500);
            ui.getPage().executeJs(LANDMARK_JS);
        });
    }
}