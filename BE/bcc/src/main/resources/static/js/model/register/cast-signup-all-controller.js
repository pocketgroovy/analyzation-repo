(function () {
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('CastSignUpAllController', ['$scope', "$http", '$window', '$modal', '$q', 'profileRegistAllResource', 'errorHandler', 'prefectureGroupValue', 'birthplaceValue', 'yubinbangoService', 'inputValidator', 'resizeImage',
        function ($scope, $http, $window, $modal, $q, profileRegistAllResource, errorHandler, prefectureGroupValue, birthplaceValue, yubinbangoService, inputValidator, resizeImage) {
            var ctrl = this;
            ctrl.prefectureGroupValue = prefectureGroupValue;
            ctrl.birthplaceValue = birthplaceValue;
            ctrl.cast = {};
            ctrl.invalid = false;
            ctrl.submitted = false;
            //生年月日用のプルダウンの値
            var time = new Date();
            var year = time.getFullYear();
            ctrl.year = [];
            ctrl.month = [];
            ctrl.day = [];
            ctrl.NowYear = year;

            const WITHLAB_SYSID = 171;
            const COCRECO_SYSID = 384;

            ctrl.init = function (cast, sysId) {
                ctrl.cast = cast;
                if (sysId) {
                    ctrl.cast.sysId = sysId;
                    let birthday = null;
                    if (sysId == WITHLAB_SYSID) {
                        birthday = new Date(new Date(ctrl.cast.birthdate).toLocaleString("ja-JP", {timeZone: "Asia/Tokyo"}));
                    } else if (sysId == COCRECO_SYSID) {
                        birthday = new Date(new Date().toLocaleString("ja-JP", {timeZone: "Asia/Tokyo"}));
                    }

                    ctrl.defaultYear = birthday.getFullYear();
                    ctrl.defaultMonth = birthday.getMonth() + 1;
                    ctrl.defaultDay = birthday.getDate();
                    if (ctrl.cast.zip) {
                        if (ctrl.cast.zip.indexOf('-') < 0) {
                            ctrl.zip1 = ctrl.cast.zip.substr(0, 3);
                            ctrl.zip2 = ctrl.cast.zip.substr(3, 4);
                        } else {
                            var zip = ctrl.cast.zip.split('-');
                            ctrl.zip1 = (zip && zip[0]) ? zip[0] : '';
                            ctrl.zip2 = (zip && zip[1]) ? zip[1] : '';
                        }
                        if (ctrl.zip1) {
                            ctrl.getYubinbango();
                        }

                    }

                    ctrl.currentPrefectureId = ctrl.cast.currentPrefecturesId;
                    // ctrl.
                } else {
                    ctrl.defaultYear = ctrl.year[0];
                    ctrl.defaultMonth = ctrl.month[0];
                    ctrl.defaultDay = ctrl.day[0];
                    ctrl.currentPrefectureId = ctrl.prefectureGroupValue[0].key;
                }

            };


            for (var y = year; y >= 1900; y--) {
                ctrl.year.push(y);
            }
            for (var m = 1; m <= 12; m++) {
                ctrl.month.push(m);
            }
            for (var d = 1; d <= 31; d++) {
                ctrl.day.push(d);
            }

            //性別の項目にクリックされたときの処理
            ctrl.inputGender = function (value) {
                ctrl.cast.gender = value;
            };

            //ラジオボタン用チェックを入れるべきか判定
            ctrl.isMatch = function (checkValue, key) {
                return angular.equals(checkValue, key);
            };

            //生成時に
            ctrl.birthCheck = function (date, datetype) {
                var birth = new Date(date);
                if (datetype === 'year') {
                    ctrl.birthYear = birth.getFullYear();
                } else if (datetype === 'month') {
                    ctrl.birthMonth = birth.getMonth() + 1;
                } else if (datetype === 'day') {
                    ctrl.birthDay = birth.getDate();
                }
            };

            ctrl.remove = function (inputIdName) {
                $(inputIdName).remove();

                if (inputIdName.match(/img1/)) {
                    $scope.bmsImageHash1 = null;
                }
                if (inputIdName.match(/img2/)) {
                    $scope.image2 = null;
                }
                if (inputIdName.match(/img3/)) {
                    $scope.image3 = null;
                }
                if (inputIdName.match(/img4/)) {
                    $scope.image4 = null;
                }
                document.getElementById(inputIdName).value = "";
            };

            function calculateAge(birthday) {
                var birth = birthday.split('-');
                var today = new Date();
                if (parseInt(birth[1], 10) * 100 + parseInt(birth[2], 10) > (today.getMonth() + 1) * 100 + today.getDate()) {
                    return today.getFullYear() - parseInt(birth[0], 10) - 1;
                }
                return today.getFullYear() - parseInt(birth[0], 10);
            }

            //親権者情報表示判定
            ctrl.minority = true;
            ctrl.validate = true;
            $scope.$watchGroup(["ctrl.birthYear", "ctrl.birthMonth", "ctrl.birthDay"], function () {
                if (ctrl.birthYear && ctrl.birthMonth && ctrl.birthDay) {
                    ctrl.cast.birthdate = ctrl.birthYear + "-" + ctrl.birthMonth + "-" + ctrl.birthDay, "yyyy-mm-dd";
                    if (calculateAge(ctrl.cast.birthdate) >= 20) {
                        ctrl.minority = false;
                        ctrl.validate = false;
                    } else {
                        ctrl.minority = true;
                        ctrl.validate = true;
                    }
                } else {
                    ctrl.minority = true;
                    ctrl.validate = true;
                }
            });

            //親権者情報入力判定
            $scope.$watchGroup(["ctrl.cast.subProfile.protectorName", "ctrl.cast.subProfile.protectorAddress", "ctrl.cast.subProfile.protectorTel"], function () {
                if (ctrl.protectorName && ctrl.protectorAddress && ctrl.protectorTel) {
                    ctrl.validate = false;
                } else {
                    ctrl.validate = true;
                }
            });

            ctrl.inputProfile = function () {
                ctrl.profileInput = true;
            };

            ctrl.backProfile = function () {
                ctrl.profileInput = false;
            };

            ctrl.checkDate = function (birthdatestr) {
                var today = new Date();
                let birthdate = new Date(birthdatestr);
                var futureDate = new Date(birthdate.getFullYear() + 20, birthdate.getMonth(), birthdate.getDate());
                if (today > futureDate) {
                    return true;
                } else {
                    return false;
                }
            };

            // 保存
            ctrl.submit = function (invalid, cast) {
                ctrl.submitted = true;
                ctrl.validAddr = ctrl.validateAddress(cast.address1) || ctrl.validateAddress(cast.address2);

                var sizeImage1 = 0;
                var sizeImage2 = 0;
                var sizeImage3 = 0;
                var sizeImage4 = 0;

                // アップロードファイルのファイルサイズチェック(MB換算)
                if ($scope.bmsImageHash1 != null ) {
                    sizeImage1 = document.getElementById("img1").files[0].size / 1048576;
                }
                if ($scope.image2 != null && document.getElementById("img2").files.length > 0) {
                    sizeImage2 = document.getElementById("img2").files[0].size / 1048576;
                }

                if ($scope.image3 != null && document.getElementById("img3").files.length > 0) {
                    sizeImage3 = document.getElementById("img3").files[0].size / 1048576;
                }
                if ($scope.image4 != null && document.getElementById("img4").files.length > 0) {
                    sizeImage4 = document.getElementById("img4").files[0].size / 1048576;
                }

                if (sizeImage1 > 10.0 || sizeImage2 > 10.0 || sizeImage3 > 10.0 || sizeImage4 > 10.0) {
                    ctrl.invalid = true;
                    ctrl.isProfileFileCheck = true;
                }

                if (invalid || ctrl.validAddr) {
                    ctrl.invalid = true;
                } else {

                    //郵便番号を結合して格納
                    if (ctrl.zip1 != null && ctrl.zip2 != null) {
                        cast.zip = ctrl.zip1 + "-" + ctrl.zip2;
                    }

                    //生年月日の値を格納
                    if (ctrl.birthYear != null && ctrl.birthMonth != null && ctrl.birthDay != null) {
                        var birthMonthStr = ctrl.birthMonth < 10 ? "0" + ctrl.birthMonth : ctrl.birthMonth;
                        var birthDayStr = ctrl.birthDay < 10 ? "0" + ctrl.birthDay : ctrl.birthDay;
                        cast.birthdate = ctrl.birthYear + "-" + birthMonthStr + "-" + birthDayStr;
                    }

                    if (!ctrl.checkDate(cast.birthdate) && (cast.subProfileForm ? ctrl.validateAddress(cast.subProfileForm.protectorAddress) : false)) {
                        ctrl.invalid = true;
                        ctrl.validAddr = true;
                        return;
                    }

                    if (cast.productionAffiliation === false) {
                        cast.productionName = null;
                    }
                    //身長の値をparseInt
                    cast.height = parseInt(cast.height);

                    var originImage1 = document.getElementById("img1").files[0];
                    var originImage2 = document.getElementById("img2").files[0];
                    var originImage3 = document.getElementById("img3").files[0];
                    var originImage4 = document.getElementById("img4").files[0];
                    var resizeTask = [];
                    var allImage = [];
                    if (originImage1 != null && $scope.bmsImageHash1 != null) {
                        resizeTask.push(resizeImage.resize(originImage1, originImage1.name, 240));
                        allImage.push(originImage1);
                    }
                    if (originImage2 != null && $scope.image2 != null) {
                        resizeTask.push(resizeImage.resize(originImage2, originImage2.name, 240));
                        allImage.push(originImage2);
                    }
                    if (originImage3 != null && $scope.image3 != null) {
                        resizeTask.push(resizeImage.resize(originImage3, originImage3.name, 240));
                        allImage.push(originImage3);
                    }
                    if (originImage4 != null && $scope.image4 != null) {
                        resizeTask.push(resizeImage.resize(originImage4, originImage4.name, 240));
                        allImage.push(originImage4);
                    }
                    //$qを使用して非同期処理を同期処理にする
                    $q.all(resizeTask).then(function (resizedImage) {
                        profileRegistAllResource.register({
                            cast: cast,
                            images: resizedImage,
                            fullImages: allImage
                        }, function (data) {
                            ctrl.registed = true;
                            ctrl.openModal();
                        }, function (err) {
                            errorHandler.castUiHandle(err);
                            console.log(err);
                        });
                    });
                }
            };

            // モーダル
            ctrl.openModal = function () {
                $modal.open({
                    templateUrl: 'cast_modal',
                    controller: 'CastModalController as ctrl',
                    size: 'lg',
                    resolve: {
                        title : function () {
                            return angular.copy('本登録が完了しました！');
                        },
                        text : function() {
                            return angular.copy('CLOUDCASTINGへようこそ！\nログイン画面へ戻ります\nはじめての方は募集オファーから参加しましょう！');
                        },
                        button : function() {
                            return angular.copy('閉じる');
                        },
                        isLogin : function() {
                            return angular.copy(true);
                        },
                        isReload : function() {
                            return angular.copy(false);
                        },
                        sysId : function (){
                            if(ctrl.cast.sysId){
                                return angular.copy(ctrl.cast.sysId);
                            }else {
                                return angular.copy(null);
                            }
                        }
                    }
                });
            };

            ctrl.validateAddress = function (value) {
                if (inputValidator.checkConstainMachineDependentCharater(value)) {
                    return true;
                }
                return false;
            };
            // Displays the retrieved address values
            ctrl.getAddressFromzipcode = function () {
                var addressList = Object.entries(yubin).find(e => e[0] === (ctrl.zip1 + ctrl.zip2));
                var address1 = "";
                var address2 = "";
                if (addressList) {
                    // display data processing
                    address1 += addressList[1][1] ? addressList[1][1] : "";

                    address1 += addressList[1][2] ? addressList[1][2] : "";
                    address2 += addressList[1][3] ? addressList[1][3] : "";

                    // zone location assignment
                    ctrl.cast.currentPrefectureId = parseInt(addressList[1][0]);
                }
                ctrl.cast.address1 = address1;
                ctrl.cast.address2 = address2;
                ctrl.validateAddress(ctrl.cast.address1);
                ctrl.validateAddress(ctrl.cast.address2);
            };

            // Get file address and assign data
            ctrl.getYubinbango = function () {
                if (ctrl.zip1) {
                    yubinbangoService.addScriptyYubinbango(ctrl.zip1);
                }
            };
        }]);
})();
