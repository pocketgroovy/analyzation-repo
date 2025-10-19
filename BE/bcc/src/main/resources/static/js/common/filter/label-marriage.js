(function(){
    'use strict';

    let app = angular.module('BijinApp');

    /**
     * 性別
     */
    app.filter('labelMarriage', function() {
    	return function(hasMarriage) {
            if (hasMarriage == 0) {
                return "未婚";
            } else if (hasMarriage == 1) {
                return "既婚";
            } else {
                return "---";
            }
    	};
    });
})();