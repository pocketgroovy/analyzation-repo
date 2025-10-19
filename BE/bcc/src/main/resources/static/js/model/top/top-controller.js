(function(){
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('TopController',["$scope", "$http", "$window", '$timeout', '$modal', 'prefectureValue', 'castOfferTypeValueResource',
        function($scope, $http, $window, $timeout, $modal, prefectureValue, castOfferTypeValueResource){

            var ctrl = this;
            ctrl.prefectureValue = prefectureValue;

            // hblab add 01/04/2021
            var offerTypeValue = {};
            castOfferTypeValueResource.query({}, function (response) {
                for(var i = 0 ; i < response.length ; i++){
                    offerTypeValue[response[i].value] = response[i].tagName;
                }
            });
            // end hblab add 01/04/2021
            ctrl.offerTypeValue = offerTypeValue;


            // 稼働都道府県表示
			ctrl.getWorkPrefectures = function(workPrefectureId) {
				var prefectureList = workPrefectureId.split(',');
				var prefectures = "";
				var count = 0;
				for (var i = 0; i < prefectureList.length; i++) {
					if (prefectureList[i] == 1) {
						if (count == 0) {
							prefectures = prefectures + prefectureValue[i + 1];
						} else {
							prefectures = prefectures + "、" + prefectureValue[i + 1];
						}
						count += 1;
					}
				}
				if (count == 47) {
					return "全国";
				} else {
					return prefectures;
				}
			}

            //各画面への遷移
            ctrl.changePage = function (path) {
                $window.location.pathname = path;
            };

            //各画面への遷移
            ctrl.changePageWithAnchor = function (path) {
                $window.location = path;
            };

            //各画面への遷移
            ctrl.openPage = function (path) {
                window.open(path,'_blank');
            };

            /*
            ctrl.topJobs = null;
            ctrl.mergeJobs = function(jobs, job) {
                jobs.unshift(job);
                ctrl.topJobs = jobs;
            }
            */

            /**
             * ジャンルとリージョンを検索条件に追加
             */
            ctrl.addSearchValue = function(genre, region) {
                ctrl.genre = genre;
                ctrl.region = region;
            }

            /**
             * 検索条件設定
             */
            ctrl.searchWithCondition = function(type) {
                if (type == 'genre') {
                    $window.location.href = '/cast/job/search/refine?genre=' + ctrl.genre + '&region=' + ctrl.region + '&type=genre';
                } else if (type == 'region') {
                    $window.location.href = '/cast/job/search/refine?genre=' + ctrl.genre + '&region=' + ctrl.region + '&type=region';
                }
            }

            /**
             * 新着案件をもっと見るボタン
             */
            ctrl.searchNewArrivals = function() {


            	$window.location.href = '/cast/job/search?genre=&region=';
            }

            ctrl.searchNewArrivals2 = function() {
                $window.location.href = '/cast/job/search?genre=&region=&tgt=audition';
            }

            /**
             * キャストのジャンル表示
             * @param notice
             */
            ctrl.displayCastGenre = function(cast) {
                var castGenreText = "";
                for (var i = 0; i < cast.castGenreIdList.length; i++) {
                    if (i == cast.castGenreIdList.length - 1) {
                        castGenreText += castGenreValue[cast.castGenreIdList[i]];
                    } else {
                        castGenreText += castGenreValue[cast.castGenreIdList[i]] + " / ";
                    }
                }
                return castGenreText;
            }

            // お知らせ詳細画面
            ctrl.openNoticeDetailModal = function (notice) {
                $window.location.pathname = '/cast/notice/' + notice.id;
            };

            // お知らせ詳細画面TH用
            ctrl.openNoticeDetailModalTh = function (notice) {
                $window.location.pathname = '/cast/notice/' + notice;
            };
            // 詳細画面
            /*
            ctrl.openDetailModal = function (job) {
                $window.location.pathname = '/cast/job/' + job.jobId;
            };

             */
            ctrl.openDetailModal = function (jobId) {
                $window.location.pathname = '/cast/job/' + jobId;
            };

            /**
             * 詳細画面(ID指定)
             */
            ctrl.openDetail = function(jobId) {
                $window.location.pathname = '/cast/job/' + jobId;
            }

            /**
             * 詳細画面(指名オファー)
             */
            ctrl.openOfferDetail = function(offerId) {
                $window.location.pathname = '/cast/offer/' + offerId;
            }

            // ポップアップモーダル表示
            $timeout(function() {
                var offers = ctrl.offers;
                ctrl.newOffer;
                ctrl.newoptionPopup = localStorage.getItem(ctrl.auth.profileCode);
                
                if(offers != null) {
            	    for (var i = 0; i < offers.length; i++) {
            		    if (offers[i].status == 6) {
            			    ctrl.newOffer = offers[i];
            			    break;
            		    }
            	    }
                }
                
            	if (ctrl.newOffer) {
                    ctrl.openTopModal();
            	} else if (ctrl.jobAlerts != null && ctrl.jobAlerts.length > 0) {
                    ctrl.openTopJobAlertModal();
                } else if (ctrl.newEpJobs != null && ctrl.newEpJobs.length > 0) {
                    ctrl.openTopEpJobModal();
                } else if (ctrl.newoptionPopup == null || ctrl.newoptionPopup != 'acs002') {
                    ctrl.openTopNewoptionPopupModal();
                }

            }, 1000);

            // 新着指名オファーモーダル表示
            ctrl.openTopModal = function () {
                $modal.open({
                    templateUrl: 'top_modal',
                    controller: 'TopModalController as ctrl',
                    size: 'lg',
                    resolve: {
                        auth: function () {
                            return angular.copy(ctrl.auth);
                        },
                        offer: function () {
                            return angular.copy(ctrl.newOffer);
                        }
                    }
                }).result.then(
                    function () {
                    },
                    function () {
                        ctrl.openTopJobAlertModal();
                    }
                );
            }

            // 稼働予定オファーモーダル表示
            ctrl.openTopJobAlertModal = function () {
                if (ctrl.jobAlerts != null && ctrl.jobAlerts.length > 0) {
                    $modal.open({
                        templateUrl: 'top_job_alert_modal',
                        controller: 'TopJobAlertModalController as ctrl',
                        size: 'lg',
                        resolve: {
                            job: function () {
                                return ctrl.jobAlerts[0];
                            },
                            offerTypeValue : function () {
                                return angular.copy(offerTypeValue);
                            }

                        }
                    }).result.then(
                        function () {
                        },
                        function () {
                            ctrl.jobAlerts.shift();
                            ctrl.openTopJobAlertModal();
                        }
                    );
                } else {
                    ctrl.openTopEpJobModal();
                }
            }

            // EP募集オファーモーダル表示
            ctrl.openTopEpJobModal = function () {

                if (ctrl.newEpJobs != null && ctrl.newEpJobs.length > 0) {

                    if (localStorage.getItem(ctrl.newEpJobs[0].jobToken) == null || localStorage.getItem(ctrl.newEpJobs[0].jobToken) != "off") {
                        $modal.open({
                            templateUrl: 'top_production_offer_modal',
                            controller: 'TopEpJobModalController as ctrl',
                            size: 'lg',
                            resolve: {
                                job: function () {
                                    return ctrl.newEpJobs[0];
                                }
                            }
                        }).result.then(
                            function () {
                            },
                            function () {
                                ctrl.newEpJobs.shift();
                                ctrl.openTopEpJobModal();
                            }
                        );
                    } else {
                        ctrl.newEpJobs.shift();
                        ctrl.openTopEpJobModal();
                    }
                } else if (ctrl.newoptionPopup == null || ctrl.newoptionPopup != 'acs002') {
                    ctrl.openTopNewoptionPopupModal();
                }
            }

            // 新機能ポップアップモーダル表示
            ctrl.openTopNewoptionPopupModal = function () {
                $modal.open({
                    templateUrl: 'top_newoption_popup_modal',
                    controller: 'TopNewOptionPopupModalController as ctrl',
                    size: 'lg',
                    resolve: {
                        auth: function () {
                            return angular.copy(ctrl.auth);
                        }
                    }
                });
            }
            ctrl.getOfferTypeLabel = function(key) {
                return offerTypeValue[key];
            }
    }]);
})();
