# ICN Comments Icon Plug-in

IBM Content Navigator (3.2.x) plug-in that shows the standard ICN comments icon in the state icon column (next to checkout, favorite, etc.) of the content list (details view) when the comment count (`ClbCommentCount`) is greater than 0 (P8 repositories, all desktops). The tooltip shows the count.

## How it works
- `CommentsIconStateIcon.js` wraps `ecm/widget/listView/decorators/common.multiStateIcon` and adds the built-in `hasNote` state (CSS class `ecmNoteIcon`) for items with comments.
- `CommentsIconResponseFilter` (`/p8/search`, `/p8/openFolder`) widens the `multiStateIcon` column to 52px so the additional icon fits.
- If the `Comments` column (`ClbCommentCount`) is not displayed, the filter reads the counts of the listed documents with one P8 query and adds them to the rows. Failures are logged (WARNING) and do not break the list.

## Build
Uses `com.ibm.icn:navigator-core:3.2.0.8` (property `navigator.version`) from the Cenit Maven repository:

    mvn package

Result: `target/icn-plugin-comments-icon.jar`.

## Deploy
ICN Admin Desktop → Plug-ins → New Plug-in → JAR file path → Load. Then reload ICN (clear the browser cache).
