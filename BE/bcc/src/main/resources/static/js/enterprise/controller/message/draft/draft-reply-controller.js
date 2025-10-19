(function(){
    'use strict';

    var app = angular.module('BijinApp');

    /**
     * レポートのキャスト一覧
     */
    app.controller('DraftReplyController',
        ['$scope', '$modal', '$window', 'bootstrapModal', 'errorHandler', 'enterpriseSnsDraftResource', 'templateResource', '$localStorage',
            function ($scope, $modal, $window, bootstrapModal, errorHandler, enterpriseSnsDraftResource, templateResource, $localStorage) {

                let ctrl = this;
                $scope.$storage = $localStorage;
                const messageDetail = localStorage.getItem('messageDetail');
                const message = JSON.parse(messageDetail)
                ctrl.jobType = message.jobType;
                ctrl.jobId = message.jobId;
                ctrl.jobName = message.jobName;
                ctrl.listReport = [];
                ctrl.newReport;

                ctrl.load = function () {

                    templateResource.getList( function (data) {
                        ctrl.templates = data;

                    }, function (err) {
                        errorHandler.handle(err);
                    });

                    ctrl.draftDetail = {}
                    ctrl.draftList = [];
                    
                    // 原稿詳細
                    enterpriseSnsDraftResource.getDetailDraft({snsPostDraftId: ctrl.snsPostDraftId, jobId: ctrl.jobId, modelId: ctrl.modelId}, function(data){
                        ctrl.draftDetail = data.data;
                    }, function(err){
                        errorHandler.handle(err);
                    });

                    enterpriseSnsDraftResource.getListPostDraft({jobId: ctrl.jobId, modelId: ctrl.modelId}, function(data){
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

                $scope.goBack = function() {
                    $window.history.back();
                };

                ctrl.changePage = function (path) {
                    $window.location = path;
                };

                ctrl.convertHTML = function (value) {
                    if(value) {
                        return value.replace(/</g, '&lt;').replace(/>/g, '&gt;')
                    }
                }

                ctrl.convertDateToJp = (timeInput) => {
                    if (timeInput == '' || timeInput == null || timeInput == undefined) {
                      return ''
                    }
                  
                    let dateTime = timeInput?.split(' ')
                    let yearMonthDay = dateTime[0]
                    let time = dateTime[1]
                    let month = yearMonthDay.split('-')[1]
                    let day = yearMonthDay.split('-')[2]
                    let hour = time.split(':')[0]
                    let minute = time.split(':')[1]
                  
                    return `${month}月${day}日 ${hour}:${minute}`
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

                ctrl.copyDraft = (snsPostDraftId, jobId, modelId) => {
                    enterpriseSnsDraftResource.copyPostDraft({snsPostDraftId: snsPostDraftId, jobId: jobId, modelId: modelId}, function(data){
                        $window.location.href = "/enterprise/message-client/report"
                    }, function(err){
                        errorHandler.handle(err);
                    });
                }

                ctrl.addReport = (jobId, modelId) => {
                    enterpriseSnsDraftResource.createNewEmptyReport({jobId: jobId, modelId: modelId}, function(data){
                        ctrl.listReport = data.data;
                        ctrl.newReport = ctrl.listReport[ctrl.listReport.length - 1]
                        ctrl.changePage('/enterprise/message-client/' +jobId+ '/' +modelId+ '/report/create-report/' + ctrl.newReport.snsPostReportId)
                    }, function(err){
                        errorHandler.handle(err);
                    });
                }
            }
        ]);
})();
