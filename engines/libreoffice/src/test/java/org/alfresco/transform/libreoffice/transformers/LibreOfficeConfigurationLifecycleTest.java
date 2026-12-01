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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.artofsolving.jodconverter.office.DefaultOfficeManagerConfiguration;
import org.artofsolving.jodconverter.office.OfficeManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedConstruction;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.test.util.ReflectionTestUtils;

class LibreOfficeConfigurationLifecycleTest
{
    @TempDir
    Path tempDir;

    @Test
    void startsAndStopsTheInjectedJodConverterOnce() throws IOException
    {
        Path profileDir = Files.createDirectory(tempDir.resolve("profile"));
        OfficeManager officeManager = mock(OfficeManager.class);

        try (MockedConstruction<DefaultOfficeManagerConfiguration> constructions = mockConstruction(
                DefaultOfficeManagerConfiguration.class,
                (configuration, context) -> when(configuration.buildOfficeManager()).thenReturn(officeManager)))
        {
            try (AnnotationConfigApplicationContext context = createContext(true, profileDir.toString()))
            {
                JodConverterSharedInstance jodConverter = context.getBean(JodConverterSharedInstance.class);
                LibreOfficeTransformer transformer = context.getBean(LibreOfficeTransformer.class);

                assertSame(jodConverter, context.getBean(JodConverter.class));
                assertSame(jodConverter, ReflectionTestUtils.getField(transformer, "jodconverter"));
                assertSame(officeManager, jodConverter.getOfficeManager());
                assertTrue(jodConverter.isAvailable());

                assertEquals(1, constructions.constructed().size());
                DefaultOfficeManagerConfiguration configuration = constructions.constructed().get(0);
                verify(configuration).setOfficeHome("/libreoffice");
                verify(configuration).setMaxTasksPerProcess(3);
                verify(configuration).setPortNumbers(2002, 2003);
                verify(configuration).setTaskExecutionTimeout(5000L);
                verify(configuration).setTaskQueueTimeout(5000L);
                verify(configuration).setConnectTimeout(5000L);
                verify(configuration).setTemplateProfileDir(profileDir.toFile());
                verify(configuration, times(1)).buildOfficeManager();
                verify(officeManager, times(1)).start();
            }

            verify(officeManager, times(1)).stop();
        }
    }

    @Test
    void disabledConfigurationDoesNotConstructAnOfficeManager()
    {
        try (MockedConstruction<DefaultOfficeManagerConfiguration> constructions = mockConstruction(
                DefaultOfficeManagerConfiguration.class))
        {
            try (AnnotationConfigApplicationContext context = createContext(false, ""))
            {
                JodConverterSharedInstance jodConverter = context.getBean(JodConverterSharedInstance.class);
                assertFalse(jodConverter.isAvailable());
                assertTrue(constructions.constructed().isEmpty());
            }
        }
    }

    private AnnotationConfigApplicationContext createContext(boolean enabled, String profileDir)
    {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test", Map.of(
                "transform.core.libreoffice.path", "/libreoffice",
                "transform.core.libreoffice.maxTasksPerProcess", "3",
                "transform.core.libreoffice.timeout", "5000",
                "transform.core.libreoffice.portNumbers", "2002,2003",
                "transform.core.libreoffice.templateProfileDir", profileDir,
                "transform.core.libreoffice.isEnabled", Boolean.toString(enabled))));
        context.register(LibreOfficeConfiguration.class, LibreOfficeTransformer.class);
        context.refresh();
        return context;
    }
}
