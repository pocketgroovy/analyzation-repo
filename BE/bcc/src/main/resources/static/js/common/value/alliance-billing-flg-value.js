(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('allianceBillingFlgValue',
    	{
			"請求書のみ" : 0,
			"カード決済のみ" : 1 ,
			"通常通り" : 2
    	});
})();