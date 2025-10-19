(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('OfferListController', ['errorHandler', 'offerResource', '$scope', '$modal', '$q', 'prefectureValue', 'bootstrapModal', '$window', 'offerStatusMap', 'userMemoResource',
		function(errorHandler, offerResource, $scope, $modal, $q, prefectureValue, bootstrapModal, $window, offerStatusMap, userMemoResource) {
			var ctrl = this;

			// js/client/value/配下のJSから取得
			ctrl.prefectureValue = prefectureValue;
			ctrl.offerStatusMap = offerStatusMap;

			ctrl.selectCasts = {};
			ctrl.serviceCastFeeFlag = {
                0: '0%',
                10 : '10%'
            };
            ctrl.serviceCastFeeValue = 10;

			$scope.substringLink = function(txt){
				var firstLink = "\[link\]";
				var lastLink = "\[\/link\]";
				var substringStr = txt.replace(firstLink , "");
				substringStr = substringStr.replace(lastLink , "");
				return substringStr;
			}

			ctrl.offerStatus = {
					99:"全て",
					0:"事務局承認待ち",
					1:"取り下げ",
					2:"不成立",
					3: "辞退",
					5:"否認",
					6:"回答待ち／回答期限切れ",
					7:"キャスト検討中",
					8:"キャスト承諾",
					10:"成立（合格）",
					11: "下書き"
			}

            ctrl.hintForId = {
				place : "部分一致"
            }

            ctrl.searchval = {
        		clientName : null,
        		kanaClientName : null,
        		castName : null,
        		jobId : null,
				jobName : null,
        		requestNum : null
            };

			ctrl.search = {
				column : null,
				value : null
			};

			ctrl.sort = {
				column : null,
				value : null
			};

            ctrl.check = {
				nameSelected : null,
				kanaSelected : null,
				castSelected : null,
				idSelected : null,
				jobNameSelected : null
            }

			ctrl.dateNow = new Date();
			ctrl.checkClientName = function (client) {
				if (client.typeId === 1) {
					if (client.usageCorporateAbbreviation === 0) {
						return client.name;
					}
					if (client.usageCorporateAbbreviation === 1) {
						return client.corporateAbbreviation + client.name;
					}
					if (client.usageCorporateAbbreviation === 2) {
						return client.name + client.corporateAbbreviation;
					}
				}
				if (client.typeId === 3) {
					return "［P］ " + client.name;
				}
				if (client.typeId === 8) {
					return "［A］ " + client.name;
				}
			}

			ctrl.words = function (input, chars) {
	            if (isNaN(chars)) return input;
	            if (chars <= 0) return '';
	            if (input && input.length > chars) {
	                input = input.substring(0, chars);
	                return input + '…';
	            }
	            return input;
	        };

			// ページ変換
			// ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
			ctrl.load = function () {

				offerResource.getPage({
					number: ctrl.page.number - 1,
					size: ctrl.page.size,
					requestNum : ctrl.searchval.requestNum,
                    clientName : ctrl.searchval.clientName,
                    kanaClientName : ctrl.searchval.kanaClientName,
                    castName : ctrl.searchval.castName,
                    jobId : ctrl.searchval.jobId,
					jobName : ctrl.searchval.jobName,
					sortColumn: ctrl.sort.column,
					order: ctrl.sort.value
				}, function (data) {
					console.log(data);
					ctrl.page = data;
					ctrl.page.number++;
				}, function (err) {
					errorHandler.handle(err);
					console.log(err);
				});
			};

			// CheckBoxクリック時
			ctrl.clickCheckBox = function(offerId, value) {

			    var castCheckIndex = document.getElementById('checkBox_'+ offerId);
				var checkElem = angular.element(castCheckIndex);
				
				if (ctrl.selectCasts[offerId]) {
					delete ctrl.selectCasts[offerId];
					checkElem.prop("checked", false);
				} else {
                    value.serviceCastFeeFlag = {
                        0: '0%',
                        10 : '10%'
                    };
					ctrl.addList(ctrl.selectCasts, value, offerId);
					checkElem.prop("checked", true);
				}

				ctrl.isApproveButtonEnable();
			}

			ctrl.selectAll = function() {
				var allSelected = true;

				for (var i = 0; i < ctrl.page.content.length; i++) {
					if (!ctrl.selectCasts[ctrl.page.content[i].offer.id]) {
						allSelected = false;
						break;
					}
				}

				for (var i = 0; i < ctrl.page.content.length; i++) {
					var offerId = ctrl.page.content[i].offer.id;
					if (ctrl.page.content[i].offer.status == 0) {
						ctrl.clickCheckBox(offerId, ctrl.page.content[i]);
					}
				}
			};

			// 連想配列 値追加
            ctrl.addList = function(checkBoxValueList, value, key){
                checkBoxValueList[key] = value;
            }

			// 一括承認ボタン 状態判定
			ctrl.isApproveButtonEnable = function() {
				if(Object.keys(ctrl.selectCasts).length > 0){
					ctrl.disableBatchCommand = false;
				}else{
					ctrl.disableBatchCommand = true;
				}
			}

			ctrl.approve = function(offer) {
				offerResource.updateStatus({id: offer.id, status: 6, passLevel: 0, serviceCastFee: ctrl.serviceCastFeeValue === 10 ? 0.1 : 0}, function (data) {
					bootstrapModal.alert('ステータスを登録しました').result.then(function () {
							$window.location.reload();
					});
				}, function (err) {
					errorHandler.handle(err);
					console.log(err);
				});
			};

			//　パスレベル
			ctrl.passLevel = function(offer, genre) {
                $modal.open({
                    templateUrl: 'job_decision_modal',
                    controller: 'JobDecisionController as ctrl',
                    size: 'lg',
                    resolve: {
                        job : function () {
                            return angular.copy(offer.job);
                        },
                        offerId : function () {
                            return angular.copy(offer.id);
                        },
                        genre : function() {
                        		return angular.copy(genre);
                        },
                        agency: function() {
							return angular.copy(null);
						},
						production: function() {
							return angular.copy(null);
						},
						offer: function () {
							return angular.copy(offer);
						}
                    }
                });
			};

            // 詳細画面
            ctrl.openDetailModal = function (job) {
                $modal.open({
                    templateUrl: 'job_detail_modal',
                    controller: 'JobDetailController as ctrl',
                    size: 'lg',
                    resolve: {
                    	job : function () {
                            return angular.copy(job);
                        }
                    }
                });
            };

			ctrl.openServiceFeeModal = function(job, client) {
				console.log(job)
				$modal.open({
					templateUrl: 'service_fee_update_modal',
					controller: 'ServiceFeeController as ctrl',
					size: 'lg',
					resolve: {
						job : function () {
							return angular.copy(job);
						},
						clientType: function () {
							return angular.copy(client.typeId);
						}
					}
				});
			}

			ctrl.openDenialModal = function (offer) {
				$modal.open({
					templateUrl: 'offer_denial_modal',
					controller: 'OfferDenialController as ctrl',
					size: 'lg',
					resolve: {
						offer : function () {
							return {
								offer : angular.copy(offer)
							}
						}
					}
				});
			};

            // クライアント詳細画面
            ctrl.openClientDetailModal = function (client) {
                userMemoResource.get({userId: client.id},
                    function (data) {
                        $modal.open({
                            templateUrl: 'client_detail_modal',
                            controller: 'ClientDetailController as ctrl',
                            size: 'lg',
                            resolve: {
                                client: function () {
                                    return {
                                        client: angular.copy(client),
                                        agency: ctrl.agency,
                                        adminRole: ctrl.role
                                    }
                                },
                                userMemo: function () {
                                    return {
                                        info: angular.copy(data.userMemo)
                                    }
                                }
                            }
                        });
                    })
            }

            //　検索値設定
            ctrl.setSearchval = function () {
            	ctrl.searchval.requestNum = ctrl.search.requestNum;
            	ctrl.searchval.clientName = ctrl.check.nameSelected ? ctrl.searchText : null;
            	ctrl.searchval.kanaClientName = ctrl.check.kanaSelected ? ctrl.searchText : null;
            	ctrl.searchval.castName = ctrl.check.castSelected ? ctrl.searchText : null;
            	ctrl.searchval.jobId = ctrl.check.idSelected ? ctrl.searchText : null;
				ctrl.searchval.jobName = ctrl.check.jobNameSelected ? ctrl.searchText : null;
            }

            // 検索時設定
			ctrl.search = function () {
            	ctrl.setSearchval();
				ctrl.sort.column = null;
				ctrl.sort.value = null;
				ctrl.page.number = 1;
				ctrl.load();
			};

			// ソート時設定
			ctrl.sort = function (sortColumn,value) {
				ctrl.sort.column = sortColumn;
				ctrl.sort.value = value;
				ctrl.page.number = 1;
				ctrl.load();
			};

            // CSV出力
            ctrl.outputCsv = function() {
                offerResource.outputCsv(function (data) {
                  bootstrapModal.alert('CSV出力処理を受け付けました。').result.then();
                }, function (err) {
                  errorHandler.handle(err);
                  console.log(err);
                });
			};
			
			ctrl.disableBatchCommand = true; //takadaTODO: 承諾ボタン有効設定ロジック変更
			ctrl.isBatchChanged = function() {
				var tmpBatchCheck = false;
				angular.forEach(ctrl.page.content, function(value){
					if(value.isBatchTarget){
						tmpBatchCheck = true;
					};
				});
				ctrl.disableBatchCommand = !tmpBatchCheck;
			};

			//　パスレベル
			ctrl.passLevelBatch = function(genre) {
				for (const key in ctrl.selectCasts) {
					if (ctrl.selectCasts[key].offer.serviceCastFee !== null &&
						ctrl.selectCasts[key].offer.serviceCastFee !== undefined &&
						ctrl.selectCasts[key].offer.serviceCastFee >= 0) {
						if (ctrl.selectCasts[key].offer.serviceCastFee === 0.1) {
							ctrl.selectCasts[key].offer.serviceCastFee = 10;
						}
					} else {
						ctrl.selectCasts[key].offer.serviceCastFee = 10;
					}
				}
                $modal.open({
                    templateUrl: 'job_decisionbatch_modal',
                    controller: 'JobDecisionBatchController as ctrl',
                    size: 'lg',
                    resolve: {
						coffers : function () {
							return {
								coffers : angular.copy(ctrl.selectCasts)
							}
						},
                        genre : function() {
                        	return angular.copy(genre);
                        },
                        serviceCastFeeValue : function() {
                             return angular.copy(ctrl.serviceCastFeeValue);
                        },

                        serviceCastFeeFlag: function() {
                             return angular.copy(ctrl.serviceCastFeeFlag);
                        },
                    }
                }).result.then(
					function (selectCasts) {
						// Close
						ctrl.selectCasts = selectCasts;
						ctrl.isApproveButtonEnable();
					},
					function (selectCasts) {
						// Dismiss
						ctrl.selectCasts = selectCasts;	
						ctrl.isApproveButtonEnable();
					}	
				);
			};

			ctrl.approveBatch = function() {
				var offerIds = [];

				angular.forEach(ctrl.selectCasts, function(value){
					offerIds.push(value.offer.id);
				});

				offerResource.updateStatusBatch({
					offerIds: offerIds,
					status: 6,
					passLevel: 0,
				}, function () {
					bootstrapModal.alert('ステータスを登録しました').result.then(function () {
						$window.location.reload();
					});
				}, function (err) {
					errorHandler.handle(err);
				});
			};

			ctrl.openDenialModalBatch = function () {

				$modal.open({
					templateUrl: 'offer_denialbatch_modal',
					controller: 'OfferDenialBatchController as ctrl',
					size: 'lg',
					resolve: {
						coffers : function () {
							return {
								coffers : angular.copy(ctrl.selectCasts)
							}
						}
					}
				}).result.then(
					function (selectCasts) {
						// Close
						ctrl.selectCasts = selectCasts;
						ctrl.isApproveButtonEnable();
					},
					function (selectCasts) {
						// Dismiss
						ctrl.selectCasts = selectCasts;	
						ctrl.isApproveButtonEnable();
					}	
				);
			};

			ctrl.changeDiscountNumber = function (coffer) {
				var norminateType = 1;
				$modal.open({
					templateUrl: 'job_change_discount_number_modal',
					controller: 'JobChangeDiscountNumberController as ctrl',
					size: 'lg',
					resolve: {
						jobId : function () {
							return angular.copy(coffer.offer.job.id);
						},
						jobType : function () {
							return angular.copy(norminateType);
						},
						offerName : function () {
							return angular.copy(coffer.offer.job.jobName);
						},
						clientType : function () {
							return angular.copy(coffer.client.typeId);
						},
						discountNumber : function () {
							return angular.copy(coffer.offer.job.passLevel ? coffer.offer.job.passLevel : 0)
						}
					}
				});
			};

			ctrl.getOfferStatus = function (status, end_date) {
				switch (status) {
					case 0:
						return "事務局承認待ち";
					case 1:
						return "取り下げ";
					case 2:
					case 4:
						return "不成立";
					case 3:
						return "辞退";
					case 5:
						return "否認";
					case 6:
						if (end_date < ctrl.dateNow) {
							return "回答期限切れ";
						} else {
							return "回答待ち";
						}
					case 7:
						return "キャスト検討中";
					case 8:
						return "キャスト承諾";
					case 9:
						return "同意待ち（クライアント側OK）";
					case 10:
						return "成立（合格）";
				}
			}
		}
	]);
})();
