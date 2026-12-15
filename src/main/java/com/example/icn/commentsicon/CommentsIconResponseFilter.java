package com.example.icn.commentsicon;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.http.HttpServletRequest;

import com.filenet.api.collection.RepositoryRowSet;
import com.filenet.api.constants.JoinComparison;
import com.filenet.api.constants.JoinOperator;
import com.filenet.api.core.ObjectStore;
import com.filenet.api.property.Properties;
import com.filenet.api.query.RepositoryRow;
import com.filenet.api.query.SearchSQL;
import com.filenet.api.query.SearchScope;
import com.ibm.ecm.extension.PluginResponseFilter;
import com.ibm.ecm.extension.PluginServiceCallbacks;
import com.ibm.ecm.json.JSONResultSetColumn;
import com.ibm.ecm.json.JSONResultSetResponse;
import com.ibm.ecm.json.JSONResultSetRow;
import com.ibm.json.java.JSONObject;

/**
 * Prepares content lists for the comments state icon:
 * <ul>
 * <li>widens the state icon column so that the additional icon fits</li>
 * <li>adds the comment count to rows if the comment count column is not displayed</li>
 * </ul>
 */
public class CommentsIconResponseFilter extends PluginResponseFilter {

    private static final Logger LOG = Logger.getLogger(CommentsIconResponseFilter.class.getName());

    static final String STATE_ICON_FIELD = "multiStateIcon";
    static final String WIDTH = "52px";
    static final String COUNT_PROPERTY = "ClbCommentCount";
    private static final Pattern GUID = Pattern
            .compile("\\{[0-9A-Fa-f]{8}-[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}-[0-9A-Fa-f]{12}\\}");

    @Override
    public String[] getFilteredServices() {
        return new String[] { "/p8/search", "/p8/openFolder" };
    }

    @Override
    public void filter(String serverType, PluginServiceCallbacks callbacks, HttpServletRequest request,
            JSONObject jsonResponse) throws Exception {
        if (!(jsonResponse instanceof JSONResultSetResponse)) {
            return;
        }
        JSONResultSetResponse resultSet = (JSONResultSetResponse) jsonResponse;
        for (int i = 0; i < resultSet.getColumnCount(); i++) {
            JSONResultSetColumn column = resultSet.getColumn(i);
            if (STATE_ICON_FIELD.equals(column.get("field"))) {
                column.put("width", WIDTH);
                column.put("widthWebKit", WIDTH);
            }
        }
        try {
            addMissingCommentCounts(callbacks, request, resultSet);
        } catch (Exception e) {
            // the list must still be shown when the count cannot be determined
            LOG.log(Level.WARNING, "Could not determine comment counts", e);
        }
    }

    private void addMissingCommentCounts(PluginServiceCallbacks callbacks, HttpServletRequest request,
            JSONResultSetResponse resultSet) {
        Object repositoryId = resultSet.get("repositoryId");
        if (repositoryId == null) {
            repositoryId = request.getParameter("repositoryId");
        }
        if (repositoryId == null) {
            LOG.warning("No repository id found, comment counts not added");
            return;
        }
        Map<String, List<JSONResultSetRow>> rowsById = new HashMap<String, List<JSONResultSetRow>>();
        for (int i = 0; i < resultSet.getRowCount(); i++) {
            JSONResultSetRow row = resultSet.getRow(i);
            if ("folder".equals(row.getMimetype()) || row.getAttributeValue(COUNT_PROPERTY) != null) {
                continue;
            }
            String guid = extractGuid(row.getId());
            if (guid != null) {
                List<JSONResultSetRow> rows = rowsById.get(guid);
                if (rows == null) {
                    rows = new ArrayList<JSONResultSetRow>();
                    rowsById.put(guid, rows);
                }
                rows.add(row);
            }
        }
        if (rowsById.isEmpty()) {
            return;
        }
        LOG.fine("Looking up comment counts for " + rowsById.size() + " rows in " + repositoryId);

        ObjectStore objectStore = callbacks.getP8ObjectStore(repositoryId.toString());
        SearchSQL sql = new SearchSQL();
        sql.setSelectList("d.Id, s." + COUNT_PROPERTY);
        sql.setFromClauseInitialValue("Document", "d", true);
        sql.setFromClauseAdditionalJoin(JoinOperator.LEFT_OUTER, "ClbSummaryData", "s", "d.VersionSeries",
                JoinComparison.EQUAL, "s.ClbSummaryVersionSeries", true);
        sql.setWhereClause("d.Id IN (" + join(rowsById.keySet()) + ")");
        RepositoryRowSet rowSet = new SearchScope(objectStore).fetchRows(sql, Integer.valueOf(rowsById.size()), null,
                Boolean.TRUE);
        for (Iterator<?> it = rowSet.iterator(); it.hasNext();) {
            Properties properties = ((RepositoryRow) it.next()).getProperties();
            String guid = properties.getIdValue("Id").toString();
            Integer count = properties.getInteger32Value(COUNT_PROPERTY);
            List<JSONResultSetRow> rows = rowsById.get(guid);
            if (rows != null && count != null) {
                for (JSONResultSetRow row : rows) {
                    row.addAttribute(COUNT_PROPERTY, count, JSONResultSetRow.TYPE_INTEGER, null, null);
                }
            }
        }
    }

    private static String extractGuid(String id) {
        if (id == null) {
            return null;
        }
        Matcher matcher = GUID.matcher(id);
        String last = null;
        while (matcher.find()) {
            last = matcher.group();
        }
        return last;
    }

    private static String join(Iterable<String> values) {
        StringBuilder sb = new StringBuilder();
        for (String value : values) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(value);
        }
        return sb.toString();
    }
}
