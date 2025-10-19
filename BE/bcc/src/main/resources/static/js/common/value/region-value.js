(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('regionValue',
		    {
    		0 : "すべてのエリア",
			1 : "北海道・東北",
			2 : "関東",
			3 : "中部",
			4 : "近畿",
			5 : "中国・四国",
			6 : "九州・沖縄"
		    }
		);
})();