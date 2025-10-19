(function(){
    'use strict';

    let app = angular.module('BijinApp');

    /**
     * 性別
     */
    app.filter('labelGender', function() {
    	return function(gender) {
            if (gender == 'male') {
                return "男性";
            } else if (gender == 'female') {
                return "女性";
            } else if (gender == 'extra') {
                return "その他";
            } else {
                return "---";
            }
    	};
    });
})();