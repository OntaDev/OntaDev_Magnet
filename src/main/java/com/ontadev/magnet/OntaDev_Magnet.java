// OntaDev_Magnet Plugin
// Авторские права (c) 2025 OntaDev
// Лицензия: MIT

package com.ontadev.magnet;

import com.ontadev.libs.ioc.PluginIoC;
import com.ontadev.libs.metrics.PluginMetrics;
import com.ontadev.libs.plugin.OntaDev_Template;
import com.ontadev.magnet.service.MagnetService;

public final class OntaDev_Magnet extends OntaDev_Template {

    @Override
    public void onPluginEnable(PluginIoC pluginIoC) {
    }

    @Override
    protected int getBStatsId() {
        return 23867;
    }

    @Override
    protected void registerMetrics(PluginMetrics metrics, PluginIoC pluginIoC) {
        MagnetService service = pluginIoC.get(MagnetService.class);
        metrics.addSingleLineChart("active_magnets", () -> service.getActiveMagnets().size());
    }
}
