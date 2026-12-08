// Task: Review the Java code below and refactor any code smells while preserving behavior.
package com.puppycrawl.tools.checkstyle.checks.javadoc;

import com.puppycrawl.tools.checkstyle.StatelessCheck;
import com.puppycrawl.tools.checkstyle.api.DetailNode;
import com.puppycrawl.tools.checkstyle.api.JavadocTokenTypes;
import com.puppycrawl.tools.checkstyle.utils.JavadocUtil;

@StatelessCheck
public class JavadocTagOrderCheck extends AbstractJavadocCheck {

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER = "javadoc.tag.order";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR = "javadoc.tag.order.error";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_2 = "javadoc.tag.order.error.2";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_3 = "javadoc.tag.order.error.3";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_4 = "javadoc.tag.order.error.4";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_5 = "javadoc.tag.order.error.5";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_6 = "javadoc.tag.order.error.6";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_7 = "javadoc.tag.order.error.7";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_8 = "javadoc.tag.order.error.8";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_9 = "javadoc.tag.order.error.9";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_10 = "javadoc.tag.order.error.10";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_11 = "javadoc.tag.order.error.11";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_12 = "javadoc.tag.order.error.12";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_13 = "javadoc.tag.order.error.13";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_14 = "javadoc.tag.order.error.14";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_15 = "javadoc.tag.order.error.15";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_16 = "javadoc.tag.order.error.16";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_17 = "javadoc.tag.order.error.17";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_18 = "javadoc.tag.order.error.18";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_19 = "javadoc.tag.order.error.19";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_20 = "javadoc.tag.order.error.20";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_21 = "javadoc.tag.order.error.21";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_22 = "javadoc.tag.order.error.22";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_23 = "javadoc.tag.order.error.23";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_24 = "javadoc.tag.order.error.24";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_25 = "javadoc.tag.order.error.25";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_26 = "javadoc.tag.order.error.26";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_27 = "javadoc.tag.order.error.27";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_28 = "javadoc.tag.order.error.28";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_29 = "javadoc.tag.order.error.29";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_30 = "javadoc.tag.order.error.30";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_31 = "javadoc.tag.order.error.31";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_32 = "javadoc.tag.order.error.32";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_33 = "javadoc.tag.order.error.33";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_34 = "javadoc.tag.order.error.34";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_35 = "javadoc.tag.order.error.35";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_36 = "javadoc.tag.order.error.36";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_37 = "javadoc.tag.order.error.37";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_38 = "javadoc.tag.order.error.38";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_39 = "javadoc.tag.order.error.39";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_40 = "javadoc.tag.order.error.40";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_41 = "javadoc.tag.order.error.41";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_42 = "javadoc.tag.order.error.42";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_43 = "javadoc.tag.order.error.43";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_44 = "javadoc.tag.order.error.44";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_45 = "javadoc.tag.order.error.45";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_46 = "javadoc.tag.order.error.46";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_47 = "javadoc.tag.order.error.47";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_48 = "javadoc.tag.order.error.48";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_49 = "javadoc.tag.order.error.49";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_50 = "javadoc.tag.order.error.50";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_51 = "javadoc.tag.order.error.51";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_52 = "javadoc.tag.order.error.52";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_53 = "javadoc.tag.order.error.53";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_54 = "javadoc.tag.order.error.54";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_55 = "javadoc.tag.order.error.55";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_56 = "javadoc.tag.order.error.56";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_57 = "javadoc.tag.order.error.57";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_58 = "javadoc.tag.order.error.58";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_59 = "javadoc.tag.order.error.59";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_60 = "javadoc.tag.order.error.60";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_61 = "javadoc.tag.order.error.61";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_62 = "javadoc.tag.order.error.62";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_63 = "javadoc.tag.order.error.63";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_64 = "javadoc.tag.order.error.64";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_65 = "javadoc.tag.order.error.65";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_66 = "javadoc.tag.order.error.66";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_67 = "javadoc.tag.order.error.67";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_68 = "javadoc.tag.order.error.68";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_69 = "javadoc.tag.order.error.69";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_70 = "javadoc.tag.order.error.70";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_71 = "javadoc.tag.order.error.71";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_72 = "javadoc.tag.order.error.72";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_73 = "javadoc.tag.order.error.73";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_74 = "javadoc.tag.order.error.74";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_75 = "javadoc.tag.order.error.75";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_76 = "javadoc.tag.order.error.76";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_77 = "javadoc.tag.order.error.77";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_78 = "javadoc.tag.order.error.78";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_79 = "javadoc.tag.order.error.79";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_80 = "javadoc.tag.order.error.80";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_81 = "javadoc.tag.order.error.81";

    /**
     * A key is pointing to the warning message text in "messages.properties"
     * file.
     */
    public static final String MSG_TAG_ORDER_ERROR_82 = "javadoc.tag.order.error.82";

    /**