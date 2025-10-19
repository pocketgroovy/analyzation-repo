(function(){
    'use strict';

    var app = angular.module('BijinApp');

    /**
     * レポートのキャスト一覧
     */
    app.controller('DraftMovieController',
        ['$scope', '$modal', '$window', 'bootstrapModal', 'errorHandler', 'inputValidator', 'enterpriseSnsDraftResource', 'templateResource', '$localStorage',
            function ($scope, $modal, $window, bootstrapModal, errorHandler, inputValidator, enterpriseSnsDraftResource, templateResource, $localStorage) {

                let ctrl = this;
                $scope.$storage = $localStorage;
                const messageDetail = localStorage.getItem('messageDetail');
                const message = JSON.parse(messageDetail)
                ctrl.jobType = message.jobType;
                ctrl.jobId = message.jobId;
                ctrl.jobName = message.jobName;
                ctrl.movie;
                ctrl.selectedVideo;
                ctrl.movieUrl;
                ctrl.tmp = {};
                ctrl.movieName;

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
                        /**
                         * 動画のデフォルト値をセットする
                         */
                        if (ctrl.draftDetail.videoType) {
                            // 1: ファイル 2: リンク（default: 1）
                            ctrl.settingVideoDraft = 1;
                            const arrSplit = ctrl.draftDetail.videoUrl.split('/')
                            ctrl.movieName = arrSplit[arrSplit.length - 1]
                            ctrl.movieUrl = ''
                        } else if (ctrl.draftDetail.videoType == null) {
                            ctrl.settingVideoDraft = 1;
                            ctrl.movieUrl = ''
                        } else {
                            ctrl.settingVideoDraft = 2;
                            ctrl.movieUrl = ctrl.draftDetail.videoUrl
                        }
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

                ctrl.openModalVideoSetting = function () {
                    $modal.open({
                        templateUrl: 'modal_setting_video',
                        controller: 'SettingVideoController as ctrl',
                        size: 'lg',
                        backdrop: 'static'
                    });
                }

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
                    if ((!ctrl.isValidUrl(ctrl.movieUrl) && ctrl.movieUrl) ||
                        ctrl.containsEmoji(ctrl.movieUrl) ||
                        (ctrl.isValidUrl(ctrl.movieUrl) && ctrl.containsEmoji(ctrl.movieUrl) && !ctrl.movieUrl)) {
                        return true
                    }
                    return false
                }

                ctrl.checkDisabled = function () {
                    if (
                      (ctrl.settingVideoDraft == 2 && !ctrl.isValidUrl(ctrl.movieUrl)) ||
                      (ctrl.settingVideoDraft == 2 && ctrl.movieUrl.length == 0) ||
                      (ctrl.settingVideoDraft == 2 && ctrl.movieUrl == ' ') ||
                      (ctrl.settingVideoDraft == 1 && !ctrl.movie && !ctrl.movieName) ||
                      (ctrl.settingVideoDraft == 1 && ctrl.movie && ctrl.movie.size > 50*1024*1024) ||
                      (ctrl.settingVideoDraft == 1 && ctrl.movie && !ctrl.movie.type.match('video.*')) ||
                      ctrl.containsEmoji(ctrl.movieUrl)
                    ) {
                      return true
                    }
                    return false
                }

                ctrl.saveDraftMovie = function () {
                    if (ctrl.settingVideoDraft == 1 && !ctrl.movie) {
                        $window.history.back();
                    } else {
                        enterpriseSnsDraftResource.saveDraftMovie({snsPostDraftId: ctrl.snsPostDraftId, movie: ctrl.movie, movieUrl: ctrl.movieUrl}, function(data){
                            $window.history.back();
                        }, function(err){
                            errorHandler.handle(err);
                        });
                    }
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
