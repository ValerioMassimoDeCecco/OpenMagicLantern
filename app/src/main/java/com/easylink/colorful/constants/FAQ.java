package com.easylink.colorful.constants;

import com.easylink.colorful.utils.LanguageUtil;

/* JADX INFO: compiled from: r8-map-id-b86b7ae8710d23d1ae7cfd68f268845999ee941f26eb499042958ffb3f7d5169 */
/* JADX INFO: loaded from: classes.dex */
public class FAQ {
    static final String HOST_FAQ_URL = "https://faq.elklotus.com/FAQ/faq.html?platform=magic_lantern";

    public static String getHelpCenterUrl() {
        return "https://faq.elklotus.com/FAQ/faq.html?platform=magic_lantern&language_code=".concat(LanguageUtil.isChnMode() ? "zh_hans" : "en");
    }
}
