/*
 * #%L
 * Alfresco Transform Core
 * %%
 * Copyright (C) 2005 - 2026 Alfresco Software Limited
 * %%
 * This file is part of the Alfresco software.
 * -
 * If the software was purchased under a paid Alfresco license, the terms of
 * the paid license agreement will prevail.  Otherwise, the software is
 * provided under the following open source license terms:
 * -
 * Alfresco is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * -
 * Alfresco is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 * -
 * You should have received a copy of the GNU Lesser General Public License
 * along with Alfresco. If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */
package org.alfresco.transform.libreoffice.transformers;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.alfresco.transform.libreoffice.patch.LibreOfficeProfileManager;

@Configuration(proxyBeanMethods = false)
public class LibreOfficeConfiguration
{
    @Value("${transform.core.libreoffice.path}")
    private String path;
    @Value("${transform.core.libreoffice.maxTasksPerProcess}")
    private String maxTasksPerProcess;
    @Value("${transform.core.libreoffice.timeout}")
    private String timeout;
    @Value("${transform.core.libreoffice.portNumbers}")
    private String portNumbers;
    @Value("${transform.core.libreoffice.templateProfileDir}")
    private String templateProfileDir;
    @Value("${transform.core.libreoffice.isEnabled}")
    private String isEnabled;

    @Bean
    public JodConverterSharedInstance jodConverter()
    {
        if (path == null || path.isEmpty())
        {
            throw new IllegalArgumentException("LibreOfficeTransformer LIBREOFFICE_HOME cannot be null or empty");
        }
        if (maxTasksPerProcess == null || maxTasksPerProcess.isEmpty() || !StringUtils.isNumeric(maxTasksPerProcess))
        {
            throw new IllegalArgumentException("LibreOfficeTransformer LIBREOFFICE_MAX_TASKS_PER_PROCESS must have a numeric value");
        }
        if (timeout == null || timeout.isEmpty() || !StringUtils.isNumeric(timeout))
        {
            throw new IllegalArgumentException("LibreOfficeTransformer LIBREOFFICE_TIMEOUT must have a numeric value");
        }
        // value parsed and validated in JodConverterSharedInstance#parsePortNumbers(String s, String sys)
        if (portNumbers == null || portNumbers.isEmpty())
        {
            throw new IllegalArgumentException("LibreOfficeTransformer LIBREOFFICE_PORT_NUMBERS variable cannot be null or empty");
        }
        if (templateProfileDir == null)
        {
            throw new IllegalArgumentException("LibreOfficeTransformer LIBREOFFICE_TEMPLATE_PROFILE_DIR variable cannot be null");
        }
        if (isEnabled == null || isEnabled.isEmpty() || !(isEnabled.equalsIgnoreCase("true") || isEnabled.equalsIgnoreCase("false")))
        {
            throw new IllegalArgumentException("LibreOfficeTransformer LIBREOFFICE_IS_ENABLED variable must be set to true/false");
        }

        LibreOfficeProfileManager profileManager = new LibreOfficeProfileManager(templateProfileDir);
        String effectiveTemplateProfileDir = profileManager.getEffectiveTemplateProfileDir();

        JodConverterSharedInstance sharedInstance = new JodConverterSharedInstance();
        sharedInstance.setOfficeHome(path);
        sharedInstance.setMaxTasksPerProcess(maxTasksPerProcess);
        sharedInstance.setTaskExecutionTimeout(timeout);
        sharedInstance.setTaskQueueTimeout(timeout);
        sharedInstance.setConnectTimeout(timeout);
        sharedInstance.setPortNumbers(portNumbers);
        sharedInstance.setEnabled(isEnabled);
        sharedInstance.setTemplateProfileDir(effectiveTemplateProfileDir);
        return sharedInstance;
    }
}
