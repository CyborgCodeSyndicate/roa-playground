package io.cyborgcode.roa.usage.common.data.constants;

import lombok.experimental.UtilityClass;

/**
 * HTTP header names that {@code org.apache.http.HttpHeaders} does not define.
 *
 * <p>Standard headers such as {@code AUTHORIZATION}, {@code LOCATION} and {@code CONTENT_TYPE} are
 * imported from {@code org.apache.http.HttpHeaders}, like the status codes from
 * {@code org.apache.http.HttpStatus}. Its 4.x version has no {@code Cookie} constant, so
 * {@code COOKIE}, which carries the OrangeHRM session, is defined here.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UtilityClass
public class Headers {

   public static final String COOKIE = "Cookie";

}
