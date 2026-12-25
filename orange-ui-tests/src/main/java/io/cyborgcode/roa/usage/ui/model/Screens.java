package io.cyborgcode.roa.usage.ui.model;

/**
 * Routes used by the OrangeHRM login and Skills flows.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum Screens {
   LOGIN("/auth/login"),
   SKILLS("/admin/viewSkills"),
   LOCATIONS("/admin/viewLocations");

   private final String path;

   Screens(String path) {
      this.path = path;
   }

   /**
    * Returns the declared path.
    */
   public String path() {
      return path;
   }
}
