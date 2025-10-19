(function(){
    'use strict';

    let app = angular.module('BijinApp');

	/**
	 * モデルの評価値をスターに変換
	 * @param evaluation model.average_evaluationの値
	 */
	app.filter('rateStar', function() {
    	return function(evaluation) {
			let label = '☆☆☆☆☆';
			switch (evaluation) {
				case 1:
					label = '★☆☆☆☆';
					break;
				case 2:
					label = '★★☆☆☆';
					break;
				case 3:
					label = '★★★☆☆';
					break;
				case 4:
					label = '★★★★☆';
					break;
				case 5:
					label = '★★★★★';
					break;
				default:
					label = '-';
					break;
			}
			return label;
    	};
    });
})();