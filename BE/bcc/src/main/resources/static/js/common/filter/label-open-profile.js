(function(){
    'use strict';

    let app = angular.module('BijinApp');

    /**
     * 公開フラグによってラベルを変更する。
     * model.is_open_profileの値によってラベルを変更する。
     *
     * @param isOpenProfile model.is_open_profileの値
     * @returns {string}
     */
    app.filter('labelOpenProfile', function() {
    	return function(isOpenProfile) {
            if   (isOpenProfile == 1) {
                return "公開";
            } else if (isOpenProfile == 0) {
                return "非公開";
            } else {
                return "-";
            }
    	};
    });
})();