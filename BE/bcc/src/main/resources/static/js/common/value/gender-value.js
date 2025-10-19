(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('genderValue',
    	{
    		"女性":"female",
    		"男性":"male",
    		"その他":"extra",
    		"female":"女性",
    		"male":"男性",
    		"extra":"その他"
    	});

		app.value('genderValueForEnterprise',
		{
			"女性":"female",
			"男性":"male",
			"その他":"extra",
			"---":null,
		});
	
})();