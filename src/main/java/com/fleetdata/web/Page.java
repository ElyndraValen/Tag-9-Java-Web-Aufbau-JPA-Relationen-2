package com.fleetdata.web;

import java.io.PrintWriter;

/** Gemeinsamer HTML-Rahmen der Servlets (Projekt 1: HTML von Hand). */
final class Page {

    private Page() {}

    static void start(PrintWriter out, String title) {
        out.println("<!DOCTYPE html><html lang='de'><head><meta charset='UTF-8'>");
        out.println("<title>" + esc(title) + "</title>");
        out.println("<link rel='stylesheet' href='resources/css/style.css'>");
        out.println("</head><body><div class='container'>");
        out.println("<h1>" + esc(title) + "</h1>");
        out.println("<nav class='nav'><a href='index.xhtml'>JSF-Seite</a> <a href='orders'>Orders (Servlet)</a> "
                + "<a href='students'>Students (Servlet)</a> <a href='tags.xhtml'>Tags (Lösung)</a></nav>");
    }

    static void end(PrintWriter out) {
        out.println("</div></body></html>");
    }

    static String esc(Object value) {
        return String.valueOf(value).replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }

    static Long parseId(String value) {
        try {
            return value == null ? null : Long.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
