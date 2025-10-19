(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('recommendLevelValue',
    	{
    	"通常案件" : 0,
    	"おすすめ募集案件" : 1,
    	"一押し案件" : 2
    	});
})();