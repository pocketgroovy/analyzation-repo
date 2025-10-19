(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('prefectureGroupeValue',
		    {
			 1 : "北海道・東北",
			 2 : "関東",
			 3 : "東海",
			 4 : "北陸・信越",
			 5 : "関西",
			 6 : "中国・四国",
			 7 : "九州・沖縄"
		    }
		);
})();