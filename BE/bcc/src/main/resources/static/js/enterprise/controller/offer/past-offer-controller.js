(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.controller('PastOfferController',
		['$scope', 'jobPastOfferResource', '$modalInstance', 'errorHandler', '$timeout', '$modal', 'bootstrapModal','$q', '$window', 'client', 'modelIds', 'enterpriseOfferTypeValueResource', 'approvalStatus',
		function($scope, jobPastOfferResource, $modalInstance, errorHandler, $timeout, $modal, bootstrapModal, $q, $window, client, modelIds, enterpriseOfferTypeValueResource, approvalStatus) {
            var ctrl = this;
            ctrl.client = client.client;
            ctrl.accountCreated = client.accountCreated == null ? '2016' : client.accountCreated;
            ctrl.kind = client.kind;
            // hblab add 01/04/2021
            var offerTypeValue = {};
            enterpriseOfferTypeValueResource.query({}, function (response) {
                for(var i = 0 ; i < response.length ; i++){
                    offerTypeValue[response[i].value] = response[i].tagName;
                }
            });
            // end hblab add 01/04/2021
            ctrl.offerTypeValue = offerTypeValue;
            ctrl.modelIds = modelIds;

            ctrl.searchCondition = null;
            ctrl.search = {
                column : 1
            }

            //検索種別
            ctrl.searchType = {
            	'オファー名で検索': 1,
            	'オファー期間で検索': 2
            };

            ctrl.page = {
                number: 0,
                size: 10,
                totalElements: -1
            };

            ctrl.paddingZero = function (num, digit) {
                return ('0000' + num).slice(-1 * digit);
            }

            var startDate = new Date(ctrl.accountCreated,1,1);
            var sy = ctrl.paddingZero(startDate.getFullYear(), 4);
            //リニューアルが（2018年7月）のため、リニューアル年以前を指定させない。
            //アカウント作成日がリニューアル以前の2018年以前であれば2018とする。
            if (sy < 2018) sy = 2018;

            var time = new Date();
            var ty = ctrl.paddingZero(time.getFullYear(), 4);

            ctrl.year = [];
            ctrl.month = [];
            for(var y = sy; y <= ty; y++){
                ctrl.year.push(y);
            }
            for(var m = 1; m <= 12; m++){
                ctrl.month.push(m);
            }

            //ラジオボタン用チェック判定
            ctrl.isMatch = function(checkValue, key){
                return angular.equals(checkValue, key)
            }
            ctrl.selectedType = function(value) {
                ctrl.search.column = value;
            }

            //依頼したいこと
            ctrl.getOfferTypeLabel = function(key) {
                return offerTypeValue[key];
            }

            //ステータス
            ctrl.getApprovalStatusLabel = function(key) {
                return approvalStatus[key];
            }

            //検索ボタン制御
            ctrl.enabledSearchBtn = function() {
                var result = 'disabled';
                if (ctrl.search.column == 1) {
                    if (ctrl.search.value1 != null && ctrl.search.value1 != '') result = '';
                }  else if(ctrl.search.column == 2) {
                    if (ctrl.search.value2 != null && ctrl.search.value3 != null) result = '';
                }
                return result;
            }

            //検索する
            ctrl.searched = function() {
                ctrl.page.number = 1;

                ctrl.search.value = null;
                if (ctrl.search.column == 1) {
                    ctrl.search.value = ctrl.search.value1;
                    ctrl.searchCondition = ctrl.search.value1;
                } else if(ctrl.search.column == 2) {
                    ctrl.search.value = ctrl.search.value2 + ctrl.paddingZero(ctrl.search.value3, 2);
                    ctrl.searchCondition = ctrl.search.value2 + "/" + ctrl.paddingZero(ctrl.search.value3, 2);
                }
                ctrl.load();
            }

            // ページ変換
            // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
            ctrl.load = function () {
                jobPastOfferResource.getPage({
                    number: ctrl.page.number - 1,
                    size: ctrl.page.size,
                    clientId: ctrl.client.id,
                    searchColumn: ctrl.search.column,
                    searchValue: ctrl.search.value
                }, function (data) {
                    ctrl.page = data;
                    ctrl.page.number++;
                }, function (err) {
                    errorHandler.handle(err);
                });
            };

            //コピーする
            ctrl.copy = function(job) {
            	jobPastOfferResource.copy({id: job.id, kind: ctrl.kind, modelIds: ctrl.modelIds},
                    function (data) {
                        bootstrapModal.alert('案件が下書き保存されました。<br/><div style="color:#ff0000; line-height:4.5em;text-align:center;">下書き保持期間は90日です。</div>').result.then(function () {
                            ctrl.job = data;
                            $modalInstance.close();
                            if (ctrl.kind == 0) {
                                $window.location.href = '/enterprise/offer-recruit/' + ctrl.job.jobToken + '?mode=edit';
                            } else if(ctrl.kind == 1) {
                                $window.location.href = '/enterprise/offer-nominate/1/' + ctrl.job.jobToken;
                            }
                        });
                    }, function (err) {
                        errorHandler.handle(err);
                    }
                );
            }

            //詳細
            ctrl.detailModal = function(job) {
				$modal.open({
					templateUrl: 'modal_past_offer_detail',
					controller: 'PastOfferDetailController as ctrl',
					size: 'max900',
                    resolve: {
                        jd : function () {
                            return angular.copy(job);
                        }
                    }
				}).result.then(function(){
					ctrl.load();
				});
            }

            // 閉じる
            ctrl.close = function () {
                $modalInstance.close();
            }
        }
    ]);
})();