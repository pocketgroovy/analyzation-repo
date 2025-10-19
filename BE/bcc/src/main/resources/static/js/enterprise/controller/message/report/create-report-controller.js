(function () {
    'use strict';

    var app = angular.module('BijinApp');

    /**
     * 投稿の報告
     */
    app.controller('ReportCreateController',
        ['$scope', '$window', '$modal', 'errorHandler', 'enterpriseSnsDraftResource', 'templateResource', '$localStorage',
            function ($scope, $window, $modal, errorHandler, enterpriseSnsDraftResource, templateResource, $localStorage) {

                let ctrl = this;
                $scope.$storage = $localStorage;
                const messageDetail = localStorage.getItem('messageDetail');
                const message = JSON.parse(messageDetail)
                ctrl.jobType = message.jobType;
                ctrl.jobId = message.jobId;
                ctrl.jobName = message.jobName;
                ctrl.selectedImage;
                $scope.noImgFlg

                ctrl.load = function () {

                    templateResource.getList(function (data) {
                        ctrl.templates = data;

                    }, function (err) {
                        errorHandler.handle(err);
                    });

                    ctrl.reportDetail = {}

                    // 原稿詳細
                    enterpriseSnsDraftResource.getDetailReportCountAll({ snsPostReportId: ctrl.snsPostReportId, jobId: ctrl.jobId, modelId: ctrl.modelId }, function (data) {
                        ctrl.reportDetail = data.data;
                        ctrl.reportDetail.postUrl = null;
                    }, function (err) {
                        errorHandler.handle(err);
                    });

                    ctrl.draftList = []
                    enterpriseSnsDraftResource.getListPostDraft({jobId: ctrl.jobId, modelId: ctrl.modelId}, function(data){
                        ctrl.draftList = data.data;
                    }, function(err){
                        errorHandler.handle(err);
                    });

                    ctrl.checkShowDot = function () {
                        if (ctrl.draftList && ctrl.draftList.length !== 0) {
                            const check = ctrl.draftList.some((item) => {
                                return (item.status == 2 || item.status == 3 || item.status == 4) && !item.view
                            })
                            return check;
                        }
                        return false
                    }

                }

                /**
                 * 初期化
                 * @param page
                */
                ctrl.init = function (jobId, modelId, snsPostReportId) {
                    ctrl.jobId = jobId;
                    ctrl.modelId = modelId;
                    ctrl.snsPostReportId = snsPostReportId;

                    /**
                     * 投稿の報告作成のデフォルト値をセットする
                     */
                    if (ctrl.settingReport == null || ctrl.settingReport == '') {
                        // 1: ファイル 2: リンク（default: 2）
                        ctrl.settingReport = 2;
                    }

                    ctrl.load();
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

                $scope.goBack = function () {
                    $window.history.back();
                };

                ctrl.openModalConfirm = function () {
                    $modal.open({
                        templateUrl: 'report_confirm_modal',
                        controller: 'ReportConfirmModalController as ctrl',
                        size: 'sm',
                        backdrop: 'static',
                        resolve: {
                            snsPostReportId : function () {
                                return  angular.copy(ctrl.reportDetail.snsPostReportId)
                            },
                            postUrl : function () {
                                return  angular.copy(ctrl.reportDetail.postUrl)
                            },
                            imageReport : function () {
                                return  ctrl.selectedImage
                            }
                        }
                    });
                };

                ctrl.isValidUrl = function (url) {
                    const urlRegex = /^((https?:\/\/)?[\w-]+(\.[\w-]+)+\.?(:\d+)?(\/\S*)?)?$/
                    if (url === '' || urlRegex.test(url)) {
                      return true
                    }
                    return false
                }

                ctrl.containsEmoji = function (str) {
                    return /(?:[\u2700-\u27bf]|(?:\ud83c[\udde6-\uddff]){2}|[\ud800-\udbff][\udc00-\udfff]|[\u0023-\u0039]\ufe0f?\u20e3|\u3299|\u3297|\u303d|\u3030|\u24c2|\ud83c[\udd70-\udd71]|\ud83c[\udd7e-\udd7f]|\ud83c\udd8e|\ud83c[\udd91-\udd9a]|\ud83c[\udde6-\uddff]|\ud83c[\ude01-\ude02]|\ud83c\ude1a|\ud83c\ude2f|\ud83c[\ude32-\ude3a]|\ud83c[\ude50-\ude51]|\u203c|\u2049|[\u25aa-\u25ab]|\u25b6|\u25c0|[\u25fb-\u25fe]|\u00a9|\u00ae|\u2122|\u2139|\ud83c\udc04|[\u2600-\u26FF]|\u2b05|\u2b06|\u2b07|\u2b1b|\u2b1c|\u2b50|\u2b55|\u231a|\u231b|\u2328|\u23cf|[\u23e9-\u23f3]|[\u23f8-\u23fa]|\ud83c\udccf|\u2934|\u2935|[\u2190-\u21ff])/.test(
                      str
                    )
                }

                ctrl.checkShowErrorUrl = function () {
                    if ((!ctrl.isValidUrl(ctrl.reportDetail.postUrl) && ctrl.reportDetail.postUrl) ||
                        ctrl.containsEmoji(ctrl.reportDetail.postUrl) ||
                        (ctrl.isValidUrl(ctrl.reportDetail.postUrl) && ctrl.containsEmoji(ctrl.reportDetail.postUrl) && !ctrl.reportDetail.postUrl)) {
                        return true
                    }
                    return false
                }

                ctrl.checkDisabled = function () {
                    if (
                      (ctrl.settingReport == 2 && !ctrl.isValidUrl(ctrl.reportDetail.postUrl)) ||
                      (ctrl.settingReport == 2 && ctrl.reportDetail.postUrl.length == 0) ||
                      (ctrl.settingReport == 2 && ctrl.reportDetail.postUrl == ' ') ||
                      (ctrl.settingReport == 1 && !ctrl.selectedImage) ||
                      (ctrl.settingReport == 1 && ctrl.selectedImage.length == 0) ||
                      ctrl.containsEmoji(ctrl.reportDetail.postUrl)
                    ) {
                      return true
                    }
                    return false
                }

                ctrl.changePage = function (path) {
                    $window.location = path;
                };
            }
        ]);
})();
