/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0, which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the
 * Eclipse Public License v. 2.0 are satisfied: GNU General Public License,
 * version 2 with the GNU Classpath Exception, which is available at
 * https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 */

package org.glassfish.rest.tck;

import java.lang.reflect.Method;

import org.jboss.arquillian.container.spi.client.protocol.metadata.HTTPContext;
import org.jboss.arquillian.container.spi.client.protocol.metadata.ProtocolMetaData;
import org.jboss.arquillian.container.spi.event.container.AfterDeploy;
import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.arquillian.core.api.Instance;
import org.jboss.arquillian.core.api.annotation.Inject;
import org.jboss.arquillian.core.api.annotation.Observes;
import org.jboss.arquillian.core.spi.LoadableExtension;
import org.jboss.arquillian.test.spi.TestClass;

/**
 * Points the TCK's clients at the GlassFish the test deployed to.
 * <p>
 * Most tests build their URLs from the system properties {@code webServerHost} and
 * {@code webServerPort}, which they read before each test. Every GlassFish of the pool has
 * its own HTTP port, and a test JVM only learns which one it leased when it deploys, so
 * this sets both from the deployment.
 * <p>
 * A test class that extends another also deploys the other's archive, which GlassFish
 * Embedded, running one archive each, runs on another port. The tests call the archive of
 * the deployment their own class declares, so the port is that deployment's.
 */
public class WebServerExtension implements LoadableExtension {

    @Override
    public void register(ExtensionBuilder builder) {
        builder.observer(WebServerPublisher.class);
    }

    public static class WebServerPublisher {

        @Inject
        private Instance<TestClass> testClass;

        @Inject
        private Instance<ProtocolMetaData> protocolMetaData;

        public void publish(@Observes AfterDeploy event) {
            TestClass test = testClass.get();
            if (test != null && !event.getDeployment().getName().equals(calledDeployment(test.getJavaClass()))) {
                return;
            }

            ProtocolMetaData metaData = protocolMetaData.get();
            if (metaData == null || !metaData.hasContext(HTTPContext.class)) {
                return;
            }

            HTTPContext context = metaData.getContexts(HTTPContext.class).iterator().next();
            System.setProperty("webServerHost", context.getHost());
            System.setProperty("webServerPort", String.valueOf(context.getPort()));
        }

        /**
         * The name of the deployment the tests of {@code type} call: the one it declares, or
         * else the one its nearest superclass declares. Each class of the TCK declares one at
         * most.
         */
        static String calledDeployment(Class<?> type) {
            for (Class<?> declaring = type; declaring != null; declaring = declaring.getSuperclass()) {
                for (Method method : declaring.getDeclaredMethods()) {
                    Deployment deployment = method.getAnnotation(Deployment.class);
                    if (deployment != null) {
                        return deployment.name();
                    }
                }
            }

            return null;
        }
    }
}
