define(["ecm/widget/listView/decorators/common"], function(common) {
	var COUNT_FALLBACK = "ClbCommentCount";

	function commentCount(item) {
		var name = typeof item._getCountPropertyName === "function" ? item._getCountPropertyName("comment") : null;
		var count = parseInt(item.getValue(name || COUNT_FALLBACK), 10);
		return isNaN(count) ? 0 : count;
	}

	var original = common.multiStateIcon;
	if (original._commentsIconPatched) {
		return common;
	}

	/**
	 * Adds the standard ICN "hasNote" (comments) state icon to the state icon column
	 * for items whose comment count is greater than 0.
	 */
	common.multiStateIcon = function(item, states, includeBlank) {
		if (item && states && states.length && states.indexOf("hasNote") < 0) {
			if (commentCount(item) > 0) {
				item.hasNote = true;
			}
			states = states.concat(["hasNote"]);
		}
		return original.call(this, item, states, includeBlank);
	};
	common.multiStateIcon._commentsIconPatched = true;
	return common;
});
