package io.cyborgcode.roa.usage.common.data;

import java.util.List;

/**
 * Keys for registered location drafts and their captured identities in the current Quest.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum LocationStorageKey {
   A_CREATION,
   B_CREATION,
   C_CREATION,
   D_CREATION,
   A_ID,
   B_ID,
   C_ID,
   D_ID;

   /** Returns the creation slots available to a location scenario. */
   public static List<LocationStorageKey> creationKeys() {
      return List.of(A_CREATION, B_CREATION, C_CREATION, D_CREATION);
   }

   /** Returns the identity slot associated with this creation slot. */
   public LocationStorageKey identifierKey() {
      return switch (this) {
         case A_CREATION -> A_ID;
         case B_CREATION -> B_ID;
         case C_CREATION -> C_ID;
         case D_CREATION -> D_ID;
         default -> throw new IllegalStateException("Expected a location creation key: " + this);
      };
   }
}
