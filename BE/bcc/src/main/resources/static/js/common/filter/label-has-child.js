(function(){
    'use strict';

    let app = angular.module('BijinApp');

    /**
     * 性別
     */
    app.filter('labelHasChild', function() {
    	return function(hasChild) {
            if (hasChild == 0) {
                return "いない";
            } else if (hasChild == 1) {
                return "いる";
            } else {
                return "---";
            }
    	};
    });
})();