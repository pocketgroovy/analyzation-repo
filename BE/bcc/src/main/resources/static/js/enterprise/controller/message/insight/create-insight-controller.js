(function () {
    'use strict';

    var app = angular.module('BijinApp');

    /**
     * 報告インサイト提出
     */
    app.controller('InsightCreateController',
        ['$scope', '$modal', '$window', 'errorHandler', 'enterpriseSnsDraftResource', 'templateResource', '$localStorage',
            function ($scope, $modal, $window, errorHandler, enterpriseSnsDraftResource, templateResource, $localStorage) {

                let ctrl = this;
                $scope.$storage = $localStorage;
                const messageDetail = localStorage.getItem('messageDetail');
                const message = JSON.parse(messageDetail)
                ctrl.jobType = message.jobType;
                ctrl.jobId = message.jobId;
                ctrl.jobName = message.jobName;
                ctrl.imgArray = [];
                ctrl.isUpdate = [];

                ctrl.load = function () {

                    templateResource.getList(function (data) {
                        ctrl.templates = data;

                    }, function (err) {
                        errorHandler.handle(err);
                    });

                    ctrl.reportDetail = {}

                    // 原稿詳細
                    enterpriseSnsDraftResource.getDetailReportCountAll({ snsPostReportId: ctrl.snsPostReportId, jobId: ctrl.jobId, modelId: ctrl.modelId }, async function (data) {
                        ctrl.reportDetail = data.data;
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

                    ctrl.load();
                    ctrl.ImgUpload();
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

                ctrl.removeIconDelete = () => {
                    $(document).ready(() => {
                        var iconDelete = document.querySelector("#delete-image");
                        if (iconDelete) {
                            iconDelete.style.display = 'none';
                        }  
                    });
                }

                ctrl.showIconDelete = () => {
                    $(document).ready(() => {
                        var iconDelete = document.querySelector("#delete-image");
                        if (iconDelete) {
                            iconDelete.style.display = 'unset';
                        }
                    });
                }

                $(document).ready(() => {
                    lightbox.option({
                        'resizeDuration': 200,
                        'wrapAround': true,
                        'alwaysShowNavOnTouchDevices': true
                    })
                    var element = document.getElementById("delete-image");
                    if (element) {
                        element.addEventListener("click", function() {
                            var _element = document.getElementsByClassName('lb-image')
                            if (_element) {
                                var src = _element[0].src;
                                var _imageName = src.split('/')
                                var imageName = _imageName[_imageName.length - 1]
                            }
                            var instance = $modal.open({
                                templateUrl: 'image_confirm_delete_modal',
                                controller: 'ImageConfirmDeleteModalController as ctrl',
                                size: 'sm',
                                backdrop: 'static',
                                resolve: {
                                    reportDetail : function () {
                                        return  angular.copy(ctrl.reportDetail)
                                    },
                                    imgArray : function () {
                                        return  ctrl.imgArray
                                    },
                                    imageName : function () {
                                        return  angular.copy(imageName)
                                    },
                                    isUpdate : function () {
                                        return  ctrl.isUpdate
                                    }                                 
                                }
                            });
                            instance.result.then(function(){
                                ctrl.imgArray = window.newImgArray;
                                if (window.newImgArray && window.newImgArray.length == 0) {
                                    var element = document.getElementById('register-report')
                                    if (element) {
                                        element.classList.add('disabled')
                                    }
                                }

                                if (ctrl.imgArray.length < 5) {
                                    var element = document.getElementById('uploadImage')
                                    if (element) {
                                        element.style.display = 'unset'
                                    }
                                }
                            });
                        });
                    }
                })

                ctrl.getImage = async function (url) {
                    return await fetch(url).then((r) => r.blob())
                }

                ctrl.ImgUpload = function () {
                    var imgWrap = "";
                    if (ctrl.imgArray.length == 0) {
                        var element = document.getElementById('register-report')
                        if (element) {
                            element.classList.add('disabled')
                        }
                    }
                  
                    $('.upload__inputfile').each(function () {
                        $(this).on('change', function (e) {
                            imgWrap = $(this).closest('.upload__box').find('.upload__img-wrap');
                            var maxLength = $(this).attr('data-max_length');
                    
                            var files = e.target.files;
                            var filesArr = Array.prototype.slice.call(files);
                            filesArr.forEach(function (f, index) {
                    
                            if (!['image/png', 'image/jpg', 'image/jpeg'].includes(f.type)) {
                                alert('選択したファイルは画像ファイルではありません、またはサイズは5MB以上です。')
                                return;
                            }

                            if (f.size > 5*1024*1024) {
                                alert('選択したファイルは画像ファイルではありません、またはサイズは5MB以上です。')
                                return;
                            }

                            if (ctrl.imgArray.length >= 0) {
                                var element = document.getElementById('register-report')
                                if (element) {
                                    element.classList.remove('disabled')
                                }
                            }
                    
                            if (ctrl.imgArray.length > 4) {
                                alert('ファイル登録可能数は5枚です。')
                                return false
                            } else {
                                var len = 0;
                                for (var i = 0; i < ctrl.imgArray.length; i++) {
                                    if (ctrl.imgArray[i] !== undefined) {
                                        len++;
                                    }
                                }
                                if (len > maxLength) {
                                    return false;
                                } else {
                                    var link = URL.createObjectURL(f)
                                    ctrl.imgArray.push({file: f, url: link});
                                    ctrl.isUpdate.push(f.type.split('/')[1])
                                    var html = "<div class='upload__img-box'><a href="+link+" data-lightbox='gallery'><img src="+link+" class='img-bg'></a></div>";
                                    imgWrap.append(html);
                                }
                            }
                                if (ctrl.imgArray.length > 4) {
                                    var element = document.getElementById('uploadImage')
                                    if (element) {
                                        element.style.display = 'none'
                                    }
                                }

                            });
                            e.target.value = ''
                        });
                    });
                  
                    $('body').on('click', ".upload__img-close", function (e) {
                        var file = $(this).parent().data("file");
                        for (var i = 0; i < ctrl.imgArray.length; i++) {
                            if (ctrl.imgArray[i].name === file) {
                            ctrl.imgArray.splice(i, 1);
                            break;
                            }
                        }
                        $(this).parent().parent().remove();
                    });
                }

                ctrl.saveInsight = function () {
                    enterpriseSnsDraftResource.saveReportInsight({snsPostReportId: ctrl.snsPostReportId, jobId: ctrl.reportDetail.jobId, modelId: ctrl.reportDetail.modelId, imageArray: ctrl.imgArray, isUpdate: ctrl.isUpdate}, function(data){
                        $window.history.back();
                    }, function(err){
                        errorHandler.handle(err);
                    });
                }

                ctrl.openModalConfirm = function () {
                    $modal.open({
                        templateUrl: 'insight_confirm_modal',
                        controller: 'InsightConfirmModalController as ctrl',
                        size: 'sm',
                        backdrop: 'static',
                        resolve: {
                            snsPostReportId : function () {
                                return  angular.copy(ctrl.reportDetail.snsPostReportId)
                            },
                            imageArray : function () {
                                return  ctrl.imgArray
                            },
                            isUpdate : function () {
                                return  ctrl.isUpdate
                            },
                            reportDetail : function () {
                                return  angular.copy(ctrl.reportDetail)
                            },
                        }
                    });
                };

                ctrl.changePage = function (path) {
                    $window.location = path;
                };

                $scope.goBack = function () {
                    $window.history.back();
                };

            }
        ]);
})();
