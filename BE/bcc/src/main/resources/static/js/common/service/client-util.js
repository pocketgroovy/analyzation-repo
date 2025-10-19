(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.service('clientUtilService', function() {
        
    	// client ID の文字列有効チェック
        this.isAvailableClientId = function(clientId) {
            var available = false;
            if (isNaN(clientId)) {
            	if (clientId.search(/^CC\d+$/i) !== -1) {
    				available = true;
    			}
            } else {
            	available = true;
            }
            return available;
        }

        // client ID の有効部分を取得
        this.extractClientId = function(clientId) {
        	var idString = null;
        	if (isNaN(clientId)) {
        		if (clientId.match(/^CC(\d+)$/i)) {
        			idString = RegExp.$1;
        		}
        	} else {
        		idString = clientId;
            }
        	return idString;
        }
    });
})();