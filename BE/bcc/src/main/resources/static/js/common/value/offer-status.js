(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.value('offerStatusMap', {
		0: '事務局承認待ち', 
		1: '取り下げ', 
		2: '不成立', 
		3: '不成立', 
		4: '不成立', 
		5: '否認', 
		6: 'オファー中', 
		7: 'キャスト検討中', 
		8: '同意待ち（キャスト側OK）', 
		9: '同意待ち（クライアント側OK）', 
		10: '成立'
	});
})();