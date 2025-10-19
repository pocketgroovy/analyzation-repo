(function(){
    'use strict';

    var app = angular.module('BijinApp');

    /**
     * レポートのキャスト一覧
     */
    app.controller('DraftTextController',
        ['$scope', '$modal', '$window', 'bootstrapModal', 'inputValidator', 'errorHandler', 'enterpriseSnsDraftResource', 'templateResource', '$localStorage',
            function ($scope, $modal, $window, bootstrapModal, inputValidator, errorHandler, enterpriseSnsDraftResource, templateResource, $localStorage) {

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

                ctrl.convertHTML = function (value) {
                    if(value) {
                        return value.replace(/</g, '&lt;').replace(/>/g, '&gt;')
                    }
                }

                ctrl.saveTextDraft = function () {
                    const data = {
                        id: ctrl.snsPostDraftId,
                        caption: ctrl.draftDetail.caption
                    }
                    enterpriseSnsDraftResource.saveTextDraft(data, function(data){
                        $window.history.back();
                    }, function(err){
                        errorHandler.handle(err);
                    });
                }

                ctrl.validateInputService = function () {
                    var inputValue = ctrl.draftText;
                    ctrl.inputServiceError = inputValidator.checkConstainMachineDependentCharater(inputValue);
                };

                ctrl.changePage = function (path) {
                    $window.location = path;
                };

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
