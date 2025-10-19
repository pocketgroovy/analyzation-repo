(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('SettlementOfferDetailController',
		['$modalInstance', 'offer', '$modal', 'prefectureValue', 'approvalStatus', 'passLevel',
		function($modalInstance, offer, $modal, prefectureValue, approvalStatus, passLevel) {
			var ctrl = this;

			//offer-list-controllerから受け渡し
			ctrl.offer = offer;

			// receiverTypeIdの値によって表示するジャンル変更
			if(ctrl.offer.receiverTypeId == 5){
				ctrl.acceptsSuggestionsTitle = "他インフルエンサーの提案を受ける/受けない";
				ctrl.offerGenre = {
					// インフルエンサージャンル
					0:"商品/サービス体験モニター",
					1:"レポート記事作成",
					2:"イベント出演",
					3:"司会・MC",
					4:"その他"
				}
			} else if(ctrl.offer.receiverTypeId == 4){
				ctrl.acceptsSuggestionsTitle = "他タレントの提案を受ける・受けない";
				ctrl.offerGenre = {
					// タレントジャンル
					0:"その他",
					6:"司会・MC",
					7:"講演会",
					8:"トークショー",
					9:"ディナーショー",
					10:"撮影会モデル",
					11:"音楽",
					12:"お笑い",
					13:"スポーツ"
				}
			} else if(ctrl.offer.receiverTypeId == 2) {
				ctrl.acceptsSuggestionsTitle = "他モデルの提案を受ける・受けない";
				ctrl.offerGenre = {
					// モデルジャンル
					0:"その他",
					1:"スチールモデル",
					2:"動画キャスト",
					3:"モニター",
					4:"エキストラ",
					5:"イベントコンパニオン",
					6:"司会・MC"
				}
			}
			ctrl.createOption = {
				0:"希望しない",
				1:"カメラマン",
				2:"動画撮影",
				3:"ページ制作",
				4:"その他"
			}
            ctrl.capacity = {
	            0:"50人未満",
	            1:"51~100",
	            2:"101~200",
	            3:"201~300",
	            4:"301~400",
	            5:"401~500",
	            6:"501~1000",
	            7:"1001~3000",
	            8:"3001~5000",
	            9:"5001~10000",
	            10:"10000以上"
            }

			ctrl.placeTypeText = ctrl.offer.placeType ? '屋外' : '屋内';
			ctrl.acceptsSuggestionsText = ctrl.offer.acceptsSuggestions ? '受ける' : '受けない';


			// キャンセル
			ctrl.dismiss = function () {
				$modalInstance.dismiss();
			}
		}
	]);
})();
