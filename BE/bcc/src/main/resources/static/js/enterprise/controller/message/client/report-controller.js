(function(){
    'use strict';

    var app = angular.module('BijinApp');

    /**
     * レポートのキャスト一覧
     */
    app.controller('ReportController',
        ['$scope', '$modal', '$window', 'errorHandler', 'offerNominationResource', 'offerRecruitmentResource', 'enterpriseSnsDraftResource', 'templateResource', '$localStorage',
            function ($scope, $modal, $window, errorHandler, offerNominationResource, offerRecruitmentResource, enterpriseSnsDraftResource, templateResource, $localStorage) {

                let ctrl = this;
                $scope.$storage = $localStorage;
                const messageDetail = localStorage.getItem('messageDetail');
                const message = JSON.parse(messageDetail)
                ctrl.job = null;
                ctrl.jobType = message.jobType;
                ctrl.jobId = message.jobId;
                ctrl.jobName = message.jobName;
                ctrl.modelId = message.userId;

                ctrl.load = function () {

                    templateResource.getList( function (data) {
                        ctrl.templates = data;

                    }, function (err) {
                        errorHandler.handle(err);
                    });

                    ctrl.draftList = []
                    ctrl.listReport = []
                    
                    // 原稿一覧を取得
                    enterpriseSnsDraftResource.getListPostDraft({jobId: ctrl.jobId, modelId: ctrl.modelId}, function(data){
                        ctrl.draftList = data.data;
                    }, function(err){
                        errorHandler.handle(err);
                    });

                    
                    // レポート一覧を取得
                    enterpriseSnsDraftResource.getListReport({jobId: ctrl.jobId, modelId: ctrl.modelId, isGetAll: true}, function(data){
                        ctrl.listReport = data.data;
                    }, function(err){
                        errorHandler.handle(err);
                    });

                    // job detailを取得
                    if (ctrl.jobType == 0) {
                        offerRecruitmentResource.getSubscriberCastInfo({ jobId: ctrl.jobId }, function (data) {
                            ctrl.job = data.recruitmentOffer;
                        }, function (err) {
                            errorHandler.handle(err);
                        });
        
                    } else {
                        offerNominationResource.getofferCastInfo({ jobId: ctrl.jobId, userId: ctrl.modelId }, function (data) {
                            ctrl.cast = angular.copy(data);
                            delete ctrl.cast.job;
                            ctrl.job = angular.copy(data.job);
        
                        }, function (err) {
                            errorHandler.handle(err);
                        });
                    }                    
                }
                
                ctrl.load();    

                /**
                 * 初期化
                 * @param page
                 */
                ctrl.init = function() {
                }

                //原稿を追加
                ctrl.createNewEmptyDraft = function () {
                    enterpriseSnsDraftResource.createNewEmptyDraft({jobId: ctrl.jobId, modelId: ctrl.modelId}, function(data){
                        $window.location.reload();
                    }, function(err){
                        errorHandler.handle(err);
                    });
                }

                //投稿の報告
                ctrl.createNewEmptyReport = function () {
                    enterpriseSnsDraftResource.createNewEmptyReport({jobId: ctrl.jobId, modelId: ctrl.modelId}, function(data){
                        const listReport = data.data
                        const newReport = listReport[listReport?.length - 1]
                        ctrl.changePage(`/enterprise/message-client/${ctrl.jobId}/${ctrl.modelId}/report/create-report/${newReport.snsPostReportId}`)
                    }, function(err){
                        errorHandler.handle(err);
                    });
                }

                ctrl.changePage = function (path) {
                    $window.location.pathname = path;
                };

                ctrl.openModalVideoSetting = function () {
                    $modal.open({
                        templateUrl: 'modal_setting_video',
                        controller: 'SettingVideoController as ctrl',
                        size: 'lg',
                        backdrop: 'static'
                    });
                }

                ctrl.adjustMessageText = function(text) {
                    //テキスト整形
                    if (text != null) {
                        if (text.length > 40) {
                            return text.substr(0, 40) + "...";
                        } else {
                            return text;
                        }
                    } else {
                        return "＊添付ファイル";
                    }
                }

                ctrl.checkShowDot = function () {
                    if (ctrl.draftList && ctrl.draftList.length !== 0) {
                        const check = ctrl.draftList.some((item) => {
                            return (item.status == 2 || item.status == 3 || item.status == 4) && !item.view
                        })
                        return check;
                    }
                    return false
                }

                ctrl.changePage = function (path) {
                    $window.location = path;
                };
            }
        ]);
})();
