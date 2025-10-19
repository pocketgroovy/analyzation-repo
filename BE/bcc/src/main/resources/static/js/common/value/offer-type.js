(function(){
	'use strict';

	var app = angular.module('BijinApp');

	app.factory('enterpriseOfferTypeResource', ['$resource', function($resource) {
		return $resource('/enterprise/api/offer-type-list');
	}]);


	app.value('offerTypeToDoDateLabel', {
		1: '撮影日',
		2: '投稿日',
		3: '利用開始日',
		4: '納品日',
		5: '出演日',
		6: '納品日',
		7: '選考参加日',
		8: '確定日'
	});

	app.value('offerTypeToCandidateDateLabel', {
		1: '撮影予定日',
		2: '投稿予定日',
		3: '利用開始予定日',
		4: '納品予定日',
		5: '出演予定日',
		6: '納品予定日',
		7: '選考参加予定日',
		8: '候補日'
	});

})();
