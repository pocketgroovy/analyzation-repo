(function(){
    'use strict';

    var app = angular.module('BijinApp');

    /**
     * レポートのキャスト一覧
     */
    app.controller('DraftDetailController',
        ['$scope', '$window', '$modal', 'errorHandler', 'enterpriseSnsDraftResource', 'templateResource', '$localStorage',
            function ($scope, $window, $modal, errorHandler, enterpriseSnsDraftResource, templateResource, $localStorage) {

                let ctrl = this;
                $scope.$storage = $localStorage;
                const messageDetail = localStorage.getItem('messageDetail');
                const message = JSON.parse(messageDetail)
                ctrl.jobType = message.jobType;
                ctrl.jobId = message.jobId;
                ctrl.jobName = message.jobName;

                ctrl.load = function () {

                    templateResource.getList( function (data) {
                        ctrl.templates = data;

                    }, function (err) {
                        errorHandler.handle(err);
                    });

                    ctrl.draftDetail = {}
                    
                    // 原稿詳細
                    enterpriseSnsDraftResource.getDetailDraft({snsPostDraftId: ctrl.snsPostDraftId, jobId: ctrl.jobId, modelId: ctrl.modelId}, function(data){
                        ctrl.draftDetail = data.data;
                    }, function(err){
                        errorHandler.handle(err);
                    });

                    enterpriseSnsDraftResource.getListDraft({jobId: ctrl.jobId, modelId: ctrl.modelId}, function(data){
                        ctrl.draftList = data.data;
                    }, function(err){
                        errorHandler.handle(err);
                    });

                }
                
                /**
                 * 初期化
                 * @param page
                */
                ctrl.init = function(jobId, modelId, snsPostDraftId) {
                    ctrl.jobId = jobId;
                    ctrl.modelId = modelId;
                    ctrl.snsPostDraftId = snsPostDraftId;
                    ctrl.load();    
                }

                ctrl.checkEnable = () => {
                    if (
                        ctrl.draftDetail.status == 0 &&
                        (ctrl.draftDetail.videoUrl ||
                          ctrl.draftDetail.videoName ||
                          ctrl.draftDetail.caption ||
                          ctrl.draftDetail.imageList.length != 0)
                      ) {
                          return true
                      }
                    return false
                }

                ctrl.updateDraftView = function () {
                    enterpriseSnsDraftResource.updateDraftView({snsPostDraftId: ctrl.snsPostDraftId, isView: true}, function(data){
                        location.pathname = "/enterprise/message-client/" + ctrl.draftDetail.jobId + "/" + ctrl.draftDetail.modelId + "/draft/" + ctrl.draftDetail.snsPostDraftId + "/reply";
                    }, function(err){
                        errorHandler.handle(err);
                    });
                }

                ctrl.adjustMessageText = function(text) {
                    //テキスト整形
                    if (text != null) {
                        if (text.length > 100) {
                            return text.substr(0, 100) + "...";
                        } else {
                            return text;
                        }
                    } else {
                        return "＊添付ファイル";
                    }
                }

                ctrl.openConfirmRegisterModal = function (snsPostDraftId) {
                    $modal.open({
                        templateUrl: 'draft_confirm_register_modal',
                        controller: 'DraftConfirmRegisterModalController as ctrl',
                        size: 'sm',
                        backdrop: 'static',
                        resolve: {
                            snsPostDraftId : function () {
                                return  angular.copy(snsPostDraftId)
                            }
                        }
                    });
                };

                ctrl.openConfirmDeleteModal = function () {
                    $modal.open({
                        templateUrl: 'draft_confirm_delete_modal',
                        controller: 'DraftConfirmDeleteModalController as ctrl',
                        size: 'sm',
                        backdrop: 'static',
                        resolve: {
                            draftDetail : function () {
                                return  angular.copy(ctrl.draftDetail)
                            }
                        }
                    });
                };

                ctrl.checkShowDot = function () {
                    if (ctrl.draftList && ctrl.draftList.length !== 0) {
                        const check = ctrl.draftList.some((item) => {
                            return (item.status == 2 || item.status == 3 || item.status == 4) && !item.isView
                        })
                        return check;
                    }
                    return false
                }

                ctrl.changePage = function (path) {
                    $window.location = path;
                };

                $scope.goBack = function() {
                    $window.history.back();
                };
            }
        ]);
})();
