(function(){
	'use strict';
	var app = angular.module('BijinApp');
	app.controller('CastSettingPhotoController',["$scope", "resizeImage", "$http", "$window", '_', "errorHandler", "bootstrapModal", "$timeout", "$q", "$modal", "urlSmallService",
		function($scope, resizeImage,$http, $window, _,  errorHandler, bootstrapModal, $timeout, $q, $modal, urlSmallService){
			var ctrl = this;

			ctrl.init = function(cast, auth){
			    ctrl.cast = cast;
			    ctrl.auth = auth;
                if (!ctrl.cast.bmsImageHash1) {
                    ctrl.cast.bmsImageHash1 = null;
                }
                if (!ctrl.cast.image2) {
                    ctrl.cast.image2 = null;
                }
                if (!ctrl.cast.image3) {
                    ctrl.cast.image3 = null;
                }
                if (!ctrl.cast.image4) {
                    ctrl.cast.image4 = null;
                }
			    if (ctrl.cast.bmsImageHash1 && !ctrl.cast.bmsImageHash1.includes("?v=")) {
			    	ctrl.cast.bmsImageHash1 = urlSmallService.changeUrlImageToIcon(ctrl.cast.bmsImageHash1) + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
			    if (ctrl.cast.image2 && !ctrl.cast.image2.includes("?v=")) {
			    	ctrl.cast.image2 = urlSmallService.changeUrlImageToIcon(ctrl.cast.image2) + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
			    if (ctrl.cast.image3 && !ctrl.cast.image3.includes("?v=")) {
			    	ctrl.cast.image3 = urlSmallService.changeUrlImageToIcon(ctrl.cast.image3) + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
			    if (ctrl.cast.image4 && !ctrl.cast.image4.includes("?v=")) {
			    	ctrl.cast.image4 = urlSmallService.changeUrlImageToIcon(ctrl.cast.image4) + "?v=" + Math.floor((Math.random() * 100) + 1);
                }
            }

            ctrl.isSaved = 0;

            ctrl.imgVisible = function (cast, no) {
                var isVisible = false;

                switch (no) {
                case 0:
                    if (cast.bmsImageHash1 && ctrl.cast.mainimg == undefined) {
                        isVisible = true;
                    } else {
                        isVisible = ctrl.cast.mainimg != null;
                    }
                    break;
                case 1:
                    if ((cast.image2 && !(cast.image2).match(/delete/)) && ctrl.cast.wholeimg == undefined) {
                        isVisible = true;
                        ctrl.isSaved = 1;
                    } else {
                        isVisible = ctrl.cast.wholeimg != null;
                    }
                    break;
                case 2:
                    if ((cast.image3 && !(cast.image3).match(/delete/)) && ctrl.cast.case1img == undefined) {
                        isVisible = true;
                        ctrl.isSaved = 1;
                    } else {
                        isVisible = ctrl.cast.case1img != null;
                    }
                    break;
                case 3:
                    if ((cast.image4 && !(cast.image4).match(/delete/)) && ctrl.cast.case2img == undefined) {
                        isVisible = true;
                        ctrl.isSaved = 1;
                    } else {
                        isVisible = ctrl.cast.case2img != null;
                    }
                    break;
                }
                return isVisible;
            };

			// 保存
			ctrl.save = function(cast, form1) {
				var file = document.getElementById("mainimg_input").files[0];
				var file2 = document.getElementById("wholeimg_input").files[0];
				var file3 = document.getElementById("case1img_input").files[0];
				var file4 = document.getElementById("case2img_input").files[0];

				let formError = {};
				if (!cast.bmsImageHash1) {
                    formError.image = !file;
                }
                if (!cast.image2) {
                    formError.image2 = !file2;
                }

				if (formError.image || formError.image2) {
                    ctrl.openAlertModal(formError);
                    return;
                }

				var resizeTask = [];
				var fileSize = 240;
				var form = new FormData();
				var allImage = [];

                // アップロードファイルのファイルサイズチェック(MB換算)
                var sizeImage1 = 0;
                if (ctrl.cast.mainimg!=null && document.getElementById("mainimg_input").files.length > 0) {
                    sizeImage1 = document.getElementById("mainimg_input").files[0].size / 1048576;
                }
                var sizeImage2 = 0;
                if (ctrl.cast.wholeimg!=null && document.getElementById("wholeimg_input").files.length > 0) {
                    sizeImage2 = document.getElementById("wholeimg_input").files[0].size / 1048576;
                }

                var sizeImage3 = 0;
                if (ctrl.cast.case1img!=null && document.getElementById("case1img_input").files.length > 0) {
                    sizeImage3 = document.getElementById("case1img_input").files[0].size / 1048576;
                }

                var sizeImage4 = 0;
                if (ctrl.cast.case2img!=null && document.getElementById("case2img_input").files.length > 0) {
                    sizeImage4 = document.getElementById("case2img_input").files[0].size / 1048576;
                }

                form1.profileImage = false;
                if (sizeImage1 > 10.0 || sizeImage2 > 10.0 || sizeImage3 > 10.0 || sizeImage4 > 10.0) {
                    form1.profileImage = true;
					ctrl.openAlertModal(form1);
                } else {
                    if(file != null && ctrl.cast.mainimg!=null){
                        var fileNameSplit = file.name.split('.');
                        var fileName = "bmsImageHash1." + fileNameSplit[fileNameSplit.length-1];
                        resizeTask.push(resizeImage.resize(file,fileName,fileSize));
                        allImage.push(file);
                    }else if(file == null && ctrl.cast.bmsImageHash1 && ctrl.cast.mainimg==null){
                        allImage.push(resizeImage.resize(new Blob([angular.toJson(ctrl.cast.bmsImageHash1)], {type: "application/json"}),"",0));
                        resizeTask.push(resizeImage.resize(new Blob([angular.toJson(ctrl.cast.bmsImageHash1)], {type: "application/json"}),"",0));
                    }
                    if(file2 != null && ctrl.cast.wholeimg!=null){
                        var fileNameSplit = file2.name.split('.');
                        var fileName2 = "image2." + fileNameSplit[fileNameSplit.length-1];
                        resizeTask.push(resizeImage.resize(file2,fileName2,fileSize));
                        allImage.push(file2);
                    }else if(file2 == null && ctrl.cast.image2 && ctrl.cast.wholeimg==null){
                        allImage.push(resizeImage.resize(new Blob([angular.toJson(ctrl.cast.image2)], {type: "application/json"}),"",0));
                        resizeTask.push(resizeImage.resize(new Blob([angular.toJson(ctrl.cast.image2)], {type: "application/json"}),"",0));
                    }
                    if(file3 != null && ctrl.cast.case1img!=null){
                        var fileNameSplit = file3.name.split('.');
                        var fileName3 = "image3." + fileNameSplit[fileNameSplit.length-1];
                        resizeTask.push(resizeImage.resize(file3,fileName3,fileSize));
                        allImage.push(file3);
                    }else if(file3 == null && ctrl.cast.image3 && ctrl.cast.case1img==null){
                        if ((ctrl.cast.image3).match(/delete/)) {
                            resizeTask.push(null);
                            allImage.push(null);
                        } else {
                            allImage.push(resizeImage.resize(new Blob([angular.toJson(ctrl.cast.image3)], {type: "application/json"}),"",0));
                            resizeTask.push(resizeImage.resize(new Blob([angular.toJson(ctrl.cast.image3)], {type: "application/json"}),"",0));
                        }
                    }
                    if(file4 != null && ctrl.cast.case2img!=null){
                        var fileNameSplit = file4.name.split('.');
                        var fileName4 = "image4." + fileNameSplit[fileNameSplit.length-1];
                        allImage.push(file4);
                        resizeTask.push(resizeImage.resize(file4,fileName4,fileSize));
                    }else if(file4 == null && ctrl.cast.image4 && ctrl.cast.case2img==null){
                        if ((ctrl.cast.image4).match(/delete/)) {
                            resizeTask.push(null);
                            allImage.push(null);
                        } else {
                            allImage.push(resizeImage.resize(new Blob([angular.toJson(ctrl.cast.image4)], {type: "application/json"}),"",0));
                            resizeTask.push(resizeImage.resize(new Blob([angular.toJson(ctrl.cast.image4)], {type: "application/json"}),"",0));
                        }
                    }
					// HBLAB 20210618 remove link small image
                    if(ctrl.cast.bmsImageHash1){
                        ctrl.cast.bmsImageHash1 = urlSmallService.removeUrlSmallImage(ctrl.cast.bmsImageHash1);
                    }
                    if(ctrl.cast.image2){
                        ctrl.cast.image2 = urlSmallService.removeUrlSmallImage(ctrl.cast.image2);
                    }
                    if(ctrl.cast.image3){
                        ctrl.cast.image3 = urlSmallService.removeUrlSmallImage(ctrl.cast.image3);
                    }
                    if(ctrl.cast.image4){
                        ctrl.cast.image4 = urlSmallService.removeUrlSmallImage(ctrl.cast.image4);
                    }

                    form.append("form", new Blob( [angular.toJson(ctrl.cast)], {type : "application/json"}));

                    if(resizeTask.length != 0){
                        $q.all(resizeTask).then(function(data){
                            for(var i = 0;i < data.length;i++){
                                if (data[i] == null) {
                                    fileName = null;
                                } else {
                                    fileName = data[i].name;
                                    if (allImage[i] instanceof Blob) {
                                        form.append("fileFullSize",allImage[i],fileName);
                                    } else {
                                        form.append("fileFullSize", allImage[i]);
                                    }
                                        form.append("file",data[i],fileName);
                                }
                            }
                            $http.post('/cast/api/profile/image/',form, {
                                headers:{"Content-type":undefined}
                                ,transformRequest: null
                            }).then(function (data) {
                                ctrl.saveImageAlert().result.then(function () {
                                    $window.location.reload();
                                });
                            }, function (err) {
                                errorHandler.castUiHandle(err);
                                console.log(err);
                            });
                        });
                    } else{
                        $http.post('/cast/api/profile/image/',form, {
                                headers:{"Content-type":undefined}
                                ,transformRequest: null
                            }).then(function (data) {
                                ctrl.openModal();
                        }, function (err) {
                            errorHandler.castUiHandle(err);
                            console.log(err);
                        });
                    }
                }
			}

            ctrl.remove = function(inputIdName) {
                var imgSrc = "";
                $(inputIdName).remove();
                if (inputIdName.match(/wholeimg/)) {
                    imgSrc = ctrl.cast.image2;
                    ctrl.cast.wholeimg = null;

                    if (ctrl.isSaved) {
                        if (imgSrc && !imgSrc.match(/noimage/)) {
                            ctrl.cast.image2 = "delete";
                        } else {
                            $('#wholeimg').attr('src', imgSrc);
                        }
                    } else {
                        ctrl.cast.image2 = null;
                    }
                    ctrl.imgVisible(ctrl.cast, 1);
                }

                if (inputIdName.match(/case1img/)) {
                    imgSrc = ctrl.cast.image3;
                    if (ctrl.isSaved) {
                        if (imgSrc!=null && !imgSrc.match(/noimage/)) {
                            ctrl.cast.case1img = null;
                            ctrl.cast.image3 = "delete";
                        } else {
                            $('#case1img').attr('src', imgSrc);
                            ctrl.cast.case1img = null;
                        }
                    } else {
                            ctrl.cast.case1img = null;
                            ctrl.cast.image3 = null;
                    }
                    ctrl.imgVisible(ctrl.cast, 2);
                }
                if (inputIdName.match(/case2img/)) {
                    imgSrc = ctrl.cast.image4;
                    if (ctrl.isSaved) {
                        if (imgSrc!=null && !imgSrc.match(/noimage/)) {
                            ctrl.cast.case2img = null;
                            ctrl.cast.image4 = "delete";
                        } else {
                            $('#case2img').attr('src', imgSrc);
                            ctrl.cast.case2img = null;
                        }
                    } else {
                            ctrl.cast.case2img = null;
                            ctrl.cast.image4 = null;
                    }
                    ctrl.imgVisible(ctrl.cast, 3);
                }
                document.getElementById(inputIdName).value = "";
            };

			//画面遷移用
			ctrl.changePage = function (path) {
				$window.location.pathname = path;
			};

            // 入力エラーモーダルを開く
            ctrl.openAlertModal = function (form) {
                $modal.open({
                    templateUrl: 'cast_setting_alert_modal',
                    controller: 'CastSettingAlertModalController as ctrl',
                    size: 'lg',
                    resolve: {
                        form : function() {
                            return form;
                        }
                    }
                });
            };

			// モーダル
			ctrl.openModal = function () {
				$modal.open({
					templateUrl: 'cast_modal',
					controller: 'CastModalController as ctrl',
					size: 'lg',
					resolve: {
						title: function() {
							return angular.copy(null);
						},
						text : function() {
							return angular.copy('プロフィール写真を更新しました。');
						},
						button : function() {
							return angular.copy('閉じる');
						},
						isLogin : function() {
							return angular.copy(false);
						},
						isReload : function() {
							return angular.copy(true);
						},
						sysId : null
					}
				});
			};

            ctrl.saveImageAlert = function () {
                $modal.open({
                    templateUrl: 'cast_modal',
                    controller: 'CastModalController as ctrl',
                    size: 'lg',
                    resolve: {
                        title: function() {
                            return angular.copy(null);
                        },
                        text : function() {
                            return angular.copy('プロフィール写真を変更しました。');
                        },
                        button : function() {
                            return angular.copy('閉じる');
                        },
                        isLogin : function() {
                            return angular.copy(false);
                        },
                        isReload : function() {
                            return angular.copy(true);
                        },
                        sysId : null
                    }
                });
            };
	}]);
})();
