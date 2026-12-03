/*
 * File: MessagingToolVersion.java - last edit:
 * Yoshiki Shibata 3-Dec-2026
 *
 * Copyright (c) 2004, 2007, 2014, 2025, 2026 by Yoshiki Shibata. All rights reserved.
 */
package msgtool;

public class MessagingToolVersion {

    private MessagingToolVersion() {
    }

    /**
     * The version is set in a static initializer, not with an initializer
     * expression, so that it is not a compile-time constant. A compile-time
     * constant would be copied into each class that uses it, and incremental
     * builds that do not recompile those classes would show an old version.
     */
    public static final String VERSION;

    static {
        VERSION = "2.63";
    }
}

// LOG
// 2.52 :  5-Sep-04 Y.Shibata moved from AboutUI
// 2.53 : 24-Nov-07	Y.Shibata I restarted working on this tool again.
// 2.60 : 23-Mar-14 Y.Shibata I restarted working on this tool again with Java 8
// 2.61 : 24-Dec-25 Y.Shibata showed IPv4 address
// 2.62 :  5-Oct-26 Y.Shibata added strike-through font style to sticky notes
// 2.63 :  3-Dec-26 Y.Shibata limited red strike-through to sticky notes and fixed sticky note font style menus
//        3-Dec-26 Y.Shibata made VERSION a non-constant so that incremental builds pick up a new version
