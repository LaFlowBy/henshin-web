package org.eclipse.emf.henshin.web.launch;

import org.apache.commons.cli.ParseException;
import org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider;
import org.eclipse.emf.henshin.web.EcoreDiagramModule;
import org.eclipse.emf.henshin.web.RuleDiagramModule;
import org.eclipse.emf.henshin.web.XMIDiagramModule;
import org.eclipse.glsp.layout.ElkLayoutEngine;
import org.eclipse.glsp.server.di.ServerModule;
import org.eclipse.glsp.server.launch.DefaultCLIParser;
import org.eclipse.glsp.server.launch.GLSPServerLauncher;
import org.eclipse.glsp.server.launch.SocketGLSPServerLauncher;
import org.eclipse.glsp.server.utils.LaunchUtil;

public final class HenshinServerLauncher {
   private HenshinServerLauncher() {
   }

   @SuppressWarnings("uncommentedmain")
   public static void main(final String[] args) throws ClassNotFoundException {
      // Nashorn is needed to be registered for Henshin
      try {
         Class.forName("org.openjdk.nashorn.api.scripting.NashornScriptEngineFactory");
      } catch (ClassNotFoundException e) {
         System.err.println(e.toString());
         throw new ClassNotFoundException(
               "JavaScript engine not found. Please add the Nashorn library to your classpath.");
      }
      String processName = "HenshinWebServer";
      try {
         DefaultCLIParser parser = new DefaultCLIParser(args, processName);

         int port = parser.parsePort();
         String host = parser.parseHostname();
         ServerModule henshinServerModule = new ServerModule()
               .configureDiagramModule(new XMIDiagramModule())
               .configureDiagramModule(new RuleDiagramModule())
               .configureDiagramModule(new EcoreDiagramModule());

         ElkLayoutEngine.initialize(new LayeredMetaDataProvider());

         GLSPServerLauncher launcher = new SocketGLSPServerLauncher(henshinServerModule);
         launcher.start(host, port, parser);
      } catch (ParseException ex) {
         ex.printStackTrace();
         LaunchUtil.printHelp(processName, DefaultCLIParser.getDefaultOptions());
      }
   }
}
