package com.example.icn.commentsicon;

import java.util.Locale;

import com.ibm.ecm.extension.Plugin;
import com.ibm.ecm.extension.PluginResponseFilter;

/**
 * Shows a comments icon in the content list when CommentCount is greater than 0.
 */
public class CommentsIconPlugin extends Plugin {

    @Override
    public String getId() {
        return "CommentsIconPlugin";
    }

    @Override
    public String getName(Locale locale) {
        return "Comments Icon Plug-in";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public String getScript() {
        return "CommentsIconPlugin.js";
    }

    @Override
    public String getDojoModule() {
        return "commentsIconPluginDojo";
    }

    @Override
    public PluginResponseFilter[] getResponseFilters() {
        return new PluginResponseFilter[] { new CommentsIconResponseFilter() };
    }
}
