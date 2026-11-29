package com.lingo.android;

public final class TranslationProfileTest {
    static int passed;
    static void test(String name, boolean condition) {
        if(!condition) throw new AssertionError(name);
        System.out.println("PASS: " + name); passed++;
    }
    static boolean invalid(String language, String prompt) {
        try { new TranslationProfile(language,prompt); return false; }
        catch(IllegalArgumentException e) {return true;}
    }
    public static void main(String[] args) {
        TranslationProfile ar = new TranslationProfile("العربية", "");
        TranslationProfile fr = new TranslationProfile("  Français  ", " Keep technical terms in English. ");
        TranslationProfile other = new TranslationProfile("Français", "Formal academic tone");
        test("Free-text language and prompt are normalized",fr.language.equals("Français") && fr.custom.equals("Keep technical terms in English."));
        test("Target language appears in actual request instructions",fr.instructions().contains("Target language: Français"));
        test("Custom prompt appears in actual request instructions",fr.instructions().contains(fr.custom));
        test("Output contract and untrusted caption handling are preserved",fr.instructions().contains("unchanged integer") && fr.instructions().contains("untrusted data"));
        test("Different languages have distinct cache identities",!ar.cacheIdentity().equals(fr.cacheIdentity()));
        test("Different prompts have distinct cache identities",!other.cacheIdentity().equals(fr.cacheIdentity()));
        test("Identical settings share cache identity",fr.sameAs(new TranslationProfile("Français",fr.custom)));
        test("Only default Arabic settings reuse legacy cache",ar.usesLegacyArabicCache() && !fr.usesLegacyArabicCache() && !new TranslationProfile("العربية","Academic").usesLegacyArabicCache());
        test("Empty and multiline language rejected",invalid("  ","") && invalid("Arabic\nEnglish",""));
        test("Excessive field lengths rejected",invalid("a".repeat(101),"") && invalid("Arabic","x".repeat(2001)));
        System.out.println(passed+" profile tests passed.");
    }
}
