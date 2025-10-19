(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('JobDecisionBatchController',
	['$scope', '$modalInstance', 'errorHandler', '$modal', 'jobResource', 'offerResource', 'passLevelConf', 'approvalStatus', 'bootstrapModal', '$window', 'genre', 'coffers', 'serviceCastFeeValue',
	function($scope, $modalInstance, errorHandler, $modal, jobResource, offerResource, passLevelConf, approvalStatus, bootstrapModal, $window, genre, coffers, serviceCastFeeValue) {
		var ctrl = this;
			
			// set job
			//ctrl.job = job;
			ctrl.coffers = coffers.coffers;
			ctrl.coffersTmp = angular.copy(coffers.coffers);



		angular.forEach(ctrl.coffers, function(value){
			value.offer.job.passLevel = 0;
		});

            // set genre
			ctrl.genre = genre;
            
            // genre（登録済の案件のgenre-idを数値型に変換）
            ctrl.selectedGenres = [];
            
            // チェックボックスクリック時
            ctrl.clickCheckBox = function(genreId) {
				// genre走査
				ctrl.genre.forEach(function(obj) {
					console.log('--------------');
					if (obj.id == genreId) {
						genre.checked = (obj.checked) ? false : true;
					}
				})
			}
            
            // private function
            var isChecked = function(list) {
				var countChecked = list.filter(function(obj) { return obj.checked; }).length;
				return (countChecked > 0) ? true : false;
            }

            ctrl.passLevel = passLevelConf;
            
            // 文字列を数値に変換
            ["ctrl.job.transportationFeeType", "ctrl.job.applicantCount", "ctrl.job.recruitmentAgeMin", "ctrl.job.recruitmentAgeMax", "ctrl.job.appearanceFee", "ctrl.job.transportationFee"].forEach(function (propData) {
                if(propData && propData != "null"){
                    propData = parseInt(propData, 10);
                }else{
                    propData = null;
                }
			});
			
			// イベント監視(モーダル範囲外orESPクリック時の処理)
			$scope.$on('modal.closing', function(event, reason, closed) {
                if (reason == "backdrop click" || reason == "escape key press")
                {
                    event.preventDefault();
					ctrl.newCoffers =  Object.keys(ctrl.coffers).
					reduce((cur, key) => { return Object.assign(cur, { [key]: ctrl.coffersTmp[key] })}, {});;
                    $modalInstance.close(ctrl.newCoffers);
                } 
            });
            
            // 送信チェックフラグ
            ctrl.canSubmit = true;
			
			ctrl.deleteCast = function(offerId) {
				delete ctrl.coffers[offerId];
			}

            // 保存
            ctrl.save = function() {
            	
				// job genreのチェックされたものだけでカンマ区切りのテキストに変換
				var saveGenreList = [];
				ctrl.genre.forEach(function(genre) {
					if (genre.checked != null && genre.checked != '' && genre.checked) {
						saveGenreList.push(genre.id);
					}
				})
				var genreString = saveGenreList.join(',');
            	
				var offerIds = [];
				var discountNumbers = [];
				var serviceCastFees = [];
				angular.forEach(ctrl.coffers, function(value){
					offerIds.push(value.offer.id);
					discountNumbers.push(value.offer.job.passLevel);
					serviceCastFees.push(value.offer.serviceCastFee === 10 ? 0.1 : 0);
				});

				ctrl.params = {
					offerIds: offerIds, 
					status: 6, 
					passLevel: 0,
					discountNumbers : discountNumbers,
					statusText: null,
					genre: genreString,
					serviceCastFees: serviceCastFees,
				};

				offerResource.updateStatusBatch(ctrl.params, function (data) {
					bootstrapModal.alert('ステータスが保存されました').result.then(function () {
							$window.location.reload();
						});
					}, function (err) {
						errorHandler.handle(err);
						console.log(err);
					});
            }

            ctrl.updateDiscountData = function (id, $event) {
				let error = false;
				angular.forEach(ctrl.coffers, function(value){
					if(value.offer.job.id == id){
						value.offer.job.passLevel = parseInt($event.target.value);
					}
					if(!error){
						error = value.offer.job.passLevel != null && value.offer.job.passLevel <= 1000 && value.offer.job.passLevel > -1 ? false : true;
					}
				});
				ctrl.canSubmit = !error;
			}

            ctrl.updateServiceCastFee = function (id, $event) {
				angular.forEach(ctrl.coffers, function(value){
					if(value.offer.job.id === id){
						value.offer.serviceCastFee = parseInt($event.target.value);
					}
				});
			}

            // キャンセル
            ctrl.dismiss = function () {
				ctrl.newCoffers =  Object.keys(ctrl.coffers).
				reduce((cur, key) => { return Object.assign(cur, { [key]: ctrl.coffersTmp[key] })}, {});;
				$modalInstance.dismiss(ctrl.newCoffers);
            }
        }
    ]);
})();