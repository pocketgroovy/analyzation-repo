(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.controller('JobDecisionController',
		['$scope', '$modalInstance', 'errorHandler', 'job', 'offerId', '$modal', 'jobResource', 'offerResource', 'passLevelConf', 'approvalStatus', 'bootstrapModal', '$window', 'genre', 'agency', 'production', 'messageReplaceValue', 'messageUrlService', 'inputValidator', 'offer',
        function($scope, $modalInstance, errorHandler, job, offerId, $modal, jobResource, offerResource, passLevelConf, approvalStatus, bootstrapModal, $window, genre, agency, production,messageReplaceValue, messageUrlService, inputValidator, offer) {
			var ctrl = this;

			//HBLAB 20210301 Add audition range
			ctrl.auditionFlag = {
				'オーディションオファー': 1,
				'非オーディションオファー' : 0
			};

			ctrl.serviceCastFeeFlag = {
            				0: '0%',
            				10 : '10%'
            };

			ctrl.auditionExternalLink = {
				'外部リンクさせる' : 1,
				'外部リンクさせない': 0
			};

			ctrl.agencyall = {};
			ctrl.productionall = {};
			ctrl.auditionFlagValue = 0;
			ctrl.auditionExternalLinkValue = 0;
			ctrl.isValidauditionExternalLink = true;

			// Check if the input tag is valid
			ctrl.isValidGenreTagInput = true;

			//初期化
			ctrl.init = function(){
				// set job
				ctrl.job = job;
				if (job.serviceCastFee == null) {
					job.serviceCastFee = 10;
				}
				// set genre
				ctrl.genre = genre;
				ctrl.messageReplaceValue = messageReplaceValue;
				ctrl.offer = offer;
				if (offer.serviceCastFee !== null &&
					offer.serviceCastFee !== undefined &&
					offer.serviceCastFee >= 0) {
					if (offer.serviceCastFee === 0.1) {
						offer.serviceCastFee = 10;
					}
				} else {
					offer.serviceCastFee = 10;
				}
				ctrl.serviceCastFeeValue = offer.serviceCastFee;
				// genre（登録済の案件のgenre-idを数値型に変換）
				ctrl.selectedGenres = [];
				if (ctrl.job.genre != null && ctrl.job.genre != '') {
						ctrl.job.genre.split(',').forEach(function(value) {
							ctrl.selectedGenres.push(Number(value));
						})
				}
				
				// checkedの管理
				ctrl.genre.forEach(function(genre) {
						var checked = false;
						if (ctrl.selectedGenres.indexOf(genre.id) > -1) {
							checked = true;
						}
						genre.checked = checked;
				})

				// 自動メッセージ取得
				ctrl.getAutoMessage();
            
				// set agency
				ctrl.agencyList = [];
				if (agency != null) {
					ctrl.agencyList = agency.map(function(obj) {
							return {code: obj[0], name: obj[1], checked: false};
					})
				}

				// set production
				ctrl.productionList = [];
				if (production != null) {
					ctrl.productionList = production.map(function(prod) {
						return {code: prod[0], name: prod[1], checked: false};
					});
				}
				
				// 公開範囲
				ctrl.displayRange = {
						'全キャスト': 0,
						'所属コードなし': 1,
						'制限する': 2
				};
				ctrl.rangeValue = 0;       // default

				ctrl.tagNotPublic = "";

				ctrl.passLevel = passLevelConf;            
				// パスレベル初期値設定
				if(ctrl.job.passLevel == null || ctrl.job.passLevel == 0) {
					ctrl.job.passLevel = 0;
				}
				
				//URL入力エリア表示ステータス
				ctrl.isUrlTextAreaVisible = false;

				ctrl.messageUrl = null;

				// 文字列を数値に変換
				["ctrl.job.transportationFeeType", "ctrl.job.applicantCount", "ctrl.job.recruitmentAgeMin", "ctrl.job.recruitmentAgeMax", "ctrl.job.appearanceFee", "ctrl.job.transportationFee"].forEach(function (propData) {
					if(propData && propData != "null"){
						propData = parseInt(propData, 10);
					}else{
						propData = null;
					}
				});
				
				// 送信チェックフラグ
				ctrl.canSubmit = true;

			}
			
            //自動メッセージ取得
            ctrl.getAutoMessage = function(){
                jobResource.getSettlementCompleteAutoMessage({id: ctrl.job.id}, function (data) {
                    ctrl.job.settlementCompleteAutoMessage = data.settlementCompleteAutoMessage;
                }, function (err) {
                    console.log(err);
                });
            }
            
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
            
            // 値を監視
            $scope.$watch('ctrl.rangeValue', function(rangeValue) {
            		if (rangeValue == 0 || rangeValue == 1) {
            			ctrl.canSubmit = true;
            		} else if (rangeValue == 2) {
            			ctrl.canSubmit = isChecked(ctrl.agencyList);
            		}
            })

			// 値を監視
			$scope.$watch('ctrl.job.passLevel', function (passLevel) {
				ctrl.job.passLevelInvalid = 1000 < passLevel;
			})
		
            // エージェント・プロダクションを選ぶたびにチェック
            ctrl.checkToSubmit = function(obj, type) {
            		// allを外すかチェック
            		if (!obj.checked) {
            			if (type == 'agency' && ctrl.agencyall.checked) {
            				ctrl.agencyall.checked = false;
            			} else if (type == 'production' && ctrl.productionall.checked) {
            				ctrl.productionall.checked = false;
            			}
            		}

            		// submitが可能か判断
            		ctrl.canSubmit = isChecked(ctrl.agencyList.concat(ctrl.productionList));
            }
            
            ctrl.toggleAllAgent = function() {
            		if (ctrl.agencyall.checked) {
            			// allにチェックする
            			ctrl.agencyList.forEach(function(agency) {
            				agency.checked = true;
            			})
            		} else {
            			// allからチェック外す
            			ctrl.agencyList.forEach(function(agency) {
            				agency.checked = false;
            			})
            		}
            		
            		// submitが可能か判断
            		ctrl.canSubmit = isChecked(ctrl.agencyList.concat(ctrl.productionList));
            }

            ctrl.toggleAllProduction = function() {
            		if (ctrl.productionall.checked) {
            			// allにチェックする
            			ctrl.productionList.forEach(function(production) {
            				production.checked = true;
            			})
            		} else {
            			// allからチェック外す
            			ctrl.productionList.forEach(function(production) {
            				production.checked = false;
            			})
            		}
            		
            		// submitが可能か判断
            		ctrl.canSubmit = isChecked(ctrl.agencyList.concat(ctrl.productionList));
			}
			
			//リンクURL入力エリアの表示切り替え
			ctrl.toggleUrlTextAreaVisible = function(){
				ctrl.isUrlTextAreaVisible = !ctrl.isUrlTextAreaVisible;
			}

			//リンクURLを反映
            ctrl.addUrlMessage = function(keyCode){
                if (keyCode == 13) {
                    if(!ctrl.job.settlementCompleteAutoMessage){
                        ctrl.job.settlementCompleteAutoMessage = "";
                    }
                    var caret =  ctrl.messageCaret.get;
                    var text = ctrl.job.settlementCompleteAutoMessage;
                    if(!!ctrl.messageUrl){
                        if(caret){
                            var former = text.slice(0,caret)
                            var latter = text.slice(caret)
                            ctrl.job.settlementCompleteAutoMessage = former + ctrl.messageReplaceValue.link.start +ctrl.messageUrl+ ctrl.messageReplaceValue.link.end +  latter;
                        }else{
                            ctrl.job.settlementCompleteAutoMessage += ctrl.messageReplaceValue.link.start +ctrl.messageUrl + ctrl.messageReplaceValue.link.end;
                        }
                    }
                    ctrl.messageUrl = null;
                    ctrl.isUrlTextAreaVisible = false;
                }
            }

			ctrl.checkTagInput = function () {
				if (ctrl.tagNotPublic === "") {
					ctrl.isValidGenreTagInput = true;
				} else {
					for (var i = 0; i < ctrl.tagNotPublic.split(",").length; i++) {
						ctrl.tagId = ctrl.tagNotPublic.split(",")[i];
						if (inputValidator.checkGenreTagInput(ctrl.tagId) === false) {
							ctrl.isValidGenreTagInput = false;
							break;
						} else {
							ctrl.isValidGenreTagInput = true;
						}
					}
				}
			}

            // 保存
            ctrl.save = function() {
            		// replace url with link tag
            		ctrl.job.settlementCompleteAutoMessage = messageUrlService.replaceURLs(ctrl.job.settlementCompleteAutoMessage);
            		// agency_codeの文字列化
            		var agencyCodes = ctrl.agencyList.concat(ctrl.productionList);
            		var agencyCodesString = agencyCodes.filter(function(agency) { return agency.checked; }).map(function(obj) { return obj.code; }).join(',');
            		
            		// job genreのチェックされたものだけでカンマ区切りのテキストに変換
            		var saveGenreList = [];
            		ctrl.genre.forEach(function(genre) {
            			if (genre.checked != null && genre.checked != '' && genre.checked) {
            				saveGenreList.push(genre.id);
            			}
            		})
            		var genreString = saveGenreList.join(',');

            		var tagNotPublicList = [];

            		if (ctrl.tagNotPublic === "") {
            			ctrl.isValidGenreTagInput = true;
					} else {
						for (var i = 0; i < ctrl.tagNotPublic.split(",").length; i++) {
							ctrl.tagId = ctrl.tagNotPublic.split(",")[i];
							if (inputValidator.checkGenreTagInput(ctrl.tagId) === false) {
								ctrl.isValidGenreTagInput = false;
								break;
							} else {
								tagNotPublicList.push(ctrl.tagId);
								ctrl.isValidGenreTagInput = true;
							}
						}
					}
            		
                ctrl.editData = {
                    id: ctrl.job.id,
                    approvalStatus: 2,
                    passLevel: parseInt(ctrl.job.passLevel, 10),
                    genre: genreString,
                    transportationFeeType: ctrl.job.transportationFeeType,
                    applicantCount: ctrl.job.applicantCount,
                    recruitmentAgeMin: ctrl.job.recruitmentAgeMin,
                    recruitmentAgeMax: ctrl.job.recruitmentAgeMax,
                    appearanceFee: ctrl.job.appearanceFee,
                    transportationFee: ctrl.job.transportationFee,
                    recommendLevel: ctrl.job.recommendLevel,
                    recommendImg: ctrl.job.recommendImg,
                    recommendRegisterDatetime: ctrl.job.recommendRegisterDatetime,
                    setLimit: ctrl.rangeValue,
                    showAgencies: agencyCodesString,
					version: ctrl.job.version,
					settlementCompleteAutoMessage: ctrl.job.settlementCompleteAutoMessage,
					//HBLAB 20210301 Get data for audition and audition external link flag
					auditionFlag: ctrl.auditionFlagValue,
					serviceCastFee: ctrl.serviceCastFeeValue == 10? 0.1 : 0,
					auditionExternalLinkFlag: ctrl.auditionFlagValue!= 0? ctrl.auditionExternalLinkValue: 0,
					tagNotPublicList: tagNotPublicList
                }
				if (ctrl.job.jobType == 1) {
					offerResource.updateStatus(
						{
							id: offerId,
							status: 6,
							passLevel: parseInt(ctrl.job.passLevel, 10),
							jobId: ctrl.job.id,
							genre: genreString,
							settlementCompleteAutoMessage: ctrl.job.settlementCompleteAutoMessage,
							serviceCastFee: ctrl.serviceCastFeeValue === 10? 0.1 : 0
						},
						function (data) {
					bootstrapModal.alert('ステータスが保存されました').result.then(function () {
							$window.location.reload();
						});
					}, function (err) {
						errorHandler.handle(err);
						console.log(err);
					});
                } else {
					if (ctrl.isValidGenreTagInput) {
						jobResource.save(ctrl.editData, function (data) {
							bootstrapModal.alert('ステータスが保存されました').result.then(function () {
								$window.location.reload();
							});
						}, function (err) {
							errorHandler.handle(err);
							console.log(err);
						});
					}
                }
            }

            // キャンセル
            ctrl.dismiss = function () {
                $modalInstance.dismiss();
            }

            //Hblab 20210305
			ctrl.checkURLReference = function (auditionExternalLinkValue) {
				if (auditionExternalLinkValue == 1 && ctrl.job.url == null){
					ctrl.isValidauditionExternalLink = false;
				}else {
					ctrl.isValidauditionExternalLink = true;
				}
			}
        }
    ]);
})();
