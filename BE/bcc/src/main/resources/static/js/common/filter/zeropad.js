(function(){
    'use strict';

    var app = angular.module('BijinApp');

    app.filter('zeropad', function() {
    	return function(input, n) {
    		if(input === undefined)
    			input = ""
    		if(input.length >= n)
    			return input
    		var zeros = "0".repeat(n);
    		return (zeros + input).slice(-1 * n)
    	};
    });
})();