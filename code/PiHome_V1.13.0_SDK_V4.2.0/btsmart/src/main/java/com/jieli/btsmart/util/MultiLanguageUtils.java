package com.jieli.btsmart.util;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.os.LocaleList;
import android.text.TextUtils;
import android.util.DisplayMetrics;

import androidx.core.os.ConfigurationCompat;
import androidx.core.os.LocaleListCompat;

import com.jieli.btsmart.MainApplication;
import com.jieli.component.utils.PreferencesHelper;

import java.util.Locale;

/**
 * Multi-language settings
 * Usage steps:
 * 1. In Application.onCreate, add registerActivityLifecycleCallbacks(MultiLanguageUtils.callbacks);
 *
 * @Override protected void attachBaseContext(Context base) {
 * //This method is called when system language or similar settings change; the app language must be reset
 * super.attachBaseContext(MultiLanguageUtils.attachBaseContext(base));
 * }
 * 2. To change the app language, call MultiLanguageUtils.changeLanguage(activity,type,type);
 */
public class MultiLanguageUtils {
    //Language
    public final static String LANGUAGE_AUTO = "auto";
    public final static String LANGUAGE_EN = "en";
    public final static String LANGUAGE_ZH = "zh";
    public final static String LANGUAGE_JA = "ja";
    //Language region
    public final static String AREA_AUTO = "AUTO";
    public final static String AREA_EN = "US";
    public final static String AREA_ZH = "CN";
    public final static String AREA_JA = "JP";
    //Cache key
    public final static String SP_LANGUAGE = "SP_LANGUAGE";
    public final static String SP_COUNTRY = "SP_COUNTRY";

    /**
     * TODO 1: Change the in-app language setting
     *
     * @param language language  zh/en
     * @param area     region
     */
    public static void changeLanguage(Context context, String language, String area) {
        if (TextUtils.equals(LANGUAGE_AUTO, language) && TextUtils.equals(AREA_AUTO, area)) {
            //If both language and region are empty, follow the system
            PreferencesHelper.putStringValue(MainApplication.getApplication(), SP_LANGUAGE, LANGUAGE_AUTO);
            PreferencesHelper.putStringValue(MainApplication.getApplication(), SP_COUNTRY, AREA_AUTO);
        } else {
            //If not empty, change the app language; true saves the language info to SharedPreferences, false does not
            Locale newLocale = new Locale(language, area);
            changeAppLanguage(context, newLocale, true);
        }
    }

    /**
     * TODO 2: Change the app language
     *
     * @param locale      language region
     * @param persistence whether to persist
     */
    public static void changeAppLanguage(Context context, Locale locale, boolean persistence) {
        Resources resources = context.getResources();
        DisplayMetrics metrics = resources.getDisplayMetrics();
        Configuration configuration = resources.getConfiguration();
        setLanguage(context, locale, configuration);
        resources.updateConfiguration(configuration, metrics);
        if (persistence) {
            saveLanguageSetting(context, locale);
        }
    }

    private static void setLanguage(Context context, Locale locale, Configuration configuration) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            configuration.setLocale(locale);
            configuration.setLocales(new LocaleList(locale));
            context.createConfigurationContext(configuration);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            configuration.setLocale(locale);
        } else {
            configuration.locale = locale;
        }
    }

    /**
     * Check whether the multi-language info in SharedPreferences matches the app's
     */
    public static boolean isSameWithSetting(Context context) {
        Locale locale = getAppLocale(context);
        String language = locale.getLanguage();
        String country = locale.getCountry();
        String sp_language = PreferencesHelper.getSharedPreferences(MainApplication.getApplication()).getString(SP_LANGUAGE,LANGUAGE_AUTO);
        String sp_country = PreferencesHelper.getSharedPreferences(MainApplication.getApplication()).getString(SP_COUNTRY, AREA_AUTO);
        if (sp_language.equals(LANGUAGE_AUTO) && sp_country.equals(AREA_AUTO)) {//The cached setting is auto
            Locale locale1 = getSystemLanguage().get(0);//System language
            sp_language = locale1.getLanguage();
            sp_country = locale1.getCountry();
        }
        if (language.equals(sp_language) && country.equals(sp_country)) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Save multi-language info to SharedPreferences
     */
    public static void saveLanguageSetting(Context context, Locale locale) {
        PreferencesHelper.putStringValue(MainApplication.getApplication(), SP_LANGUAGE, locale.getLanguage());
        PreferencesHelper.putStringValue(MainApplication.getApplication(), SP_COUNTRY, locale.getCountry());
    }

    /**
     * Get app language
     */
    public static Locale getAppLocale(Context context) {
        Locale local;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            local = context.getResources().getConfiguration().getLocales().get(0);
        } else {
            local = context.getResources().getConfiguration().locale;
        }
        return local;
    }

    /**
     * Get system language
     */
    public static LocaleListCompat getSystemLanguage() {
        Configuration configuration = Resources.getSystem().getConfiguration();
        LocaleListCompat locales = ConfigurationCompat.getLocales(configuration);
        return locales;
    }

    //Register the Activity lifecycle callbacks; this must be added, because on some versions language switching does not revert without it
    //registerActivityLifecycleCallbacks(callbacks);
    public static Application.ActivityLifecycleCallbacks callbacks = new Application.ActivityLifecycleCallbacks() {
        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            String language = PreferencesHelper.getSharedPreferences(MainApplication.getApplication()).getString(SP_LANGUAGE,LANGUAGE_AUTO);
            String country = PreferencesHelper.getSharedPreferences(MainApplication.getApplication()).getString(SP_COUNTRY, AREA_AUTO);
            //Force-change the app language; unlike the old version, which did not switch by default, the language is now forcibly switched by default
            if (!isSameWithSetting(activity)) {//How to tell "auto" apart
                if (TextUtils.equals(LANGUAGE_AUTO, language) && TextUtils.equals(AREA_AUTO, country)) {
                    Locale locale = getSystemLanguage().get(0);
                    language = locale.getLanguage();
                    country = locale.getCountry();
                }
                Locale locale = new Locale(language, country);
                changeAppLanguage(activity.getApplicationContext(), locale, false);
                changeAppLanguage(activity, locale, false);
            }
        }

        @Override
        public void onActivityStarted(Activity activity) {

        }

        @Override
        public void onActivityResumed(Activity activity) {

        }

        @Override
        public void onActivityPaused(Activity activity) {

        }

        @Override
        public void onActivityStopped(Activity activity) {

        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {

        }

        @Override
        public void onActivityDestroyed(Activity activity) {

        }
    };

}
